.class public final Lwwg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lj$/util/Spliterator;


# instance fields
.field a:Lj$/util/Spliterator;

.field final b:Lj$/util/Spliterator;

.field final c:Ljava/util/function/Function;

.field d:I

.field e:J


# direct methods
.method public constructor <init>(Lj$/util/Spliterator;Lj$/util/Spliterator;Ljava/util/function/Function;IJ)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwwg;->a:Lj$/util/Spliterator;

    .line 5
    .line 6
    iput-object p2, p0, Lwwg;->b:Lj$/util/Spliterator;

    .line 7
    .line 8
    iput-object p3, p0, Lwwg;->c:Ljava/util/function/Function;

    .line 9
    .line 10
    iput p4, p0, Lwwg;->d:I

    .line 11
    .line 12
    iput-wide p5, p0, Lwwg;->e:J

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final characteristics()I
    .locals 0

    .line 1
    iget p0, p0, Lwwg;->d:I

    .line 2
    .line 3
    return p0
.end method

.method public final estimateSize()J
    .locals 5

    .line 1
    iget-object v0, p0, Lwwg;->a:Lj$/util/Spliterator;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-wide v1, p0, Lwwg;->e:J

    .line 6
    .line 7
    invoke-interface {v0}, Lj$/util/Spliterator;->estimateSize()J

    .line 8
    .line 9
    .line 10
    move-result-wide v3

    .line 11
    invoke-static {v1, v2, v3, v4}, Ljava/lang/Math;->max(JJ)J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    iput-wide v0, p0, Lwwg;->e:J

    .line 16
    .line 17
    :cond_0
    iget-wide v0, p0, Lwwg;->e:J

    .line 18
    .line 19
    const-wide/16 v2, 0x0

    .line 20
    .line 21
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->max(JJ)J

    .line 22
    .line 23
    .line 24
    move-result-wide v0

    .line 25
    return-wide v0
.end method

.method public final forEachRemaining(Ljava/util/function/Consumer;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lwwg;->a:Lj$/util/Spliterator;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1}, Lj$/util/Spliterator;->forEachRemaining(Ljava/util/function/Consumer;)V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lwwg;->a:Lj$/util/Spliterator;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lwwg;->b:Lj$/util/Spliterator;

    .line 12
    .line 13
    new-instance v1, Lwwe;

    .line 14
    .line 15
    invoke-direct {v1, p1}, Lwwe;-><init>(Ljava/util/function/Consumer;)V

    .line 16
    .line 17
    .line 18
    invoke-interface {v0, v1}, Lj$/util/Spliterator;->forEachRemaining(Ljava/util/function/Consumer;)V

    .line 19
    .line 20
    .line 21
    const-wide/16 v0, 0x0

    .line 22
    .line 23
    iput-wide v0, p0, Lwwg;->e:J

    .line 24
    .line 25
    return-void
.end method

.method public final synthetic getComparator()Ljava/util/Comparator;
    .locals 0

    .line 1
    invoke-static {p0}, Lj$/util/Spliterator$-CC;->$default$getComparator(Lj$/util/Spliterator;)Ljava/util/Comparator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic getExactSizeIfKnown()J
    .locals 2

    .line 1
    invoke-static {p0}, Lj$/util/Spliterator$-CC;->$default$getExactSizeIfKnown(Lj$/util/Spliterator;)J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    return-wide v0
.end method

.method public final synthetic hasCharacteristics(I)Z
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/Spliterator$-CC;->$default$hasCharacteristics(Lj$/util/Spliterator;I)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final tryAdvance(Ljava/util/function/Consumer;)Z
    .locals 4

    .line 1
    :goto_0
    iget-object v0, p0, Lwwg;->a:Lj$/util/Spliterator;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-interface {v0, p1}, Lj$/util/Spliterator;->tryAdvance(Ljava/util/function/Consumer;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    iget-wide v0, p0, Lwwg;->e:J

    .line 12
    .line 13
    const-wide v2, 0x7fffffffffffffffL

    .line 14
    .line 15
    .line 16
    .line 17
    .line 18
    cmp-long p1, v0, v2

    .line 19
    .line 20
    if-eqz p1, :cond_0

    .line 21
    .line 22
    const-wide/16 v2, -0x1

    .line 23
    .line 24
    add-long/2addr v0, v2

    .line 25
    iput-wide v0, p0, Lwwg;->e:J

    .line 26
    .line 27
    :cond_0
    const/4 p0, 0x1

    .line 28
    goto :goto_1

    .line 29
    :cond_1
    const/4 v0, 0x0

    .line 30
    iput-object v0, p0, Lwwg;->a:Lj$/util/Spliterator;

    .line 31
    .line 32
    iget-object v0, p0, Lwwg;->b:Lj$/util/Spliterator;

    .line 33
    .line 34
    new-instance v1, Lwwf;

    .line 35
    .line 36
    const/4 v2, 0x0

    .line 37
    invoke-direct {v1, p0, v2}, Lwwf;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    invoke-interface {v0, v1}, Lj$/util/Spliterator;->tryAdvance(Ljava/util/function/Consumer;)Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-nez v0, :cond_2

    .line 45
    .line 46
    move p0, v2

    .line 47
    :goto_1
    return p0

    .line 48
    :cond_2
    goto :goto_0
.end method

.method public final trySplit()Lj$/util/Spliterator;
    .locals 8

    .line 1
    iget-object v0, p0, Lwwg;->b:Lj$/util/Spliterator;

    .line 2
    .line 3
    invoke-interface {v0}, Lj$/util/Spliterator;->trySplit()Lj$/util/Spliterator;

    .line 4
    .line 5
    .line 6
    move-result-object v2

    .line 7
    const/4 v7, 0x0

    .line 8
    if-eqz v2, :cond_1

    .line 9
    .line 10
    iget v0, p0, Lwwg;->d:I

    .line 11
    .line 12
    and-int/lit8 v4, v0, -0x41

    .line 13
    .line 14
    invoke-virtual {p0}, Lwwg;->estimateSize()J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    const-wide v5, 0x7fffffffffffffffL

    .line 19
    .line 20
    .line 21
    .line 22
    .line 23
    cmp-long v3, v0, v5

    .line 24
    .line 25
    if-gez v3, :cond_0

    .line 26
    .line 27
    const-wide/16 v5, 0x2

    .line 28
    .line 29
    div-long/2addr v0, v5

    .line 30
    iget-wide v5, p0, Lwwg;->e:J

    .line 31
    .line 32
    sub-long/2addr v5, v0

    .line 33
    iput-wide v5, p0, Lwwg;->e:J

    .line 34
    .line 35
    iput v4, p0, Lwwg;->d:I

    .line 36
    .line 37
    :cond_0
    move-wide v5, v0

    .line 38
    iget-object v1, p0, Lwwg;->a:Lj$/util/Spliterator;

    .line 39
    .line 40
    iget-object v3, p0, Lwwg;->c:Ljava/util/function/Function;

    .line 41
    .line 42
    new-instance v0, Lwwg;

    .line 43
    .line 44
    invoke-direct/range {v0 .. v6}, Lwwg;-><init>(Lj$/util/Spliterator;Lj$/util/Spliterator;Ljava/util/function/Function;IJ)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    iget-object v0, p0, Lwwg;->a:Lj$/util/Spliterator;

    .line 49
    .line 50
    if-eqz v0, :cond_2

    .line 51
    .line 52
    :goto_0
    iput-object v7, p0, Lwwg;->a:Lj$/util/Spliterator;

    .line 53
    .line 54
    move-object v7, v0

    .line 55
    :cond_2
    return-object v7
.end method
