.class public abstract Lj$/util/stream/e4;
.super Ljava/util/concurrent/CountedCompleter;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/util/stream/d6;


# instance fields
.field public final a:Lj$/util/Spliterator;

.field public final b:Lj$/util/stream/a;

.field public final c:J

.field public final d:J

.field public final e:J

.field public f:I

.field public g:I


# direct methods
.method public constructor <init>(Lj$/util/Spliterator;Lj$/util/stream/a;I)V
    .locals 0

    .line 82
    invoke-direct {p0}, Ljava/util/concurrent/CountedCompleter;-><init>()V

    .line 83
    iput-object p1, p0, Lj$/util/stream/e4;->a:Lj$/util/Spliterator;

    .line 84
    iput-object p2, p0, Lj$/util/stream/e4;->b:Lj$/util/stream/a;

    .line 85
    invoke-interface {p1}, Lj$/util/Spliterator;->estimateSize()J

    move-result-wide p1

    invoke-static {p1, p2}, Lj$/util/stream/d;->g(J)J

    move-result-wide p1

    iput-wide p1, p0, Lj$/util/stream/e4;->c:J

    const-wide/16 p1, 0x0

    .line 86
    iput-wide p1, p0, Lj$/util/stream/e4;->d:J

    int-to-long p1, p3

    .line 87
    iput-wide p1, p0, Lj$/util/stream/e4;->e:J

    return-void
.end method

.method public constructor <init>(Lj$/util/stream/e4;Lj$/util/Spliterator;JJI)V
    .locals 2

    .line 1
    invoke-direct {p0, p1}, Ljava/util/concurrent/CountedCompleter;-><init>(Ljava/util/concurrent/CountedCompleter;)V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lj$/util/stream/e4;->a:Lj$/util/Spliterator;

    .line 5
    .line 6
    iget-object p2, p1, Lj$/util/stream/e4;->b:Lj$/util/stream/a;

    .line 7
    .line 8
    iput-object p2, p0, Lj$/util/stream/e4;->b:Lj$/util/stream/a;

    .line 9
    .line 10
    iget-wide p1, p1, Lj$/util/stream/e4;->c:J

    .line 11
    .line 12
    iput-wide p1, p0, Lj$/util/stream/e4;->c:J

    .line 13
    .line 14
    iput-wide p3, p0, Lj$/util/stream/e4;->d:J

    .line 15
    .line 16
    iput-wide p5, p0, Lj$/util/stream/e4;->e:J

    .line 17
    .line 18
    const-wide/16 p0, 0x0

    .line 19
    .line 20
    cmp-long p2, p3, p0

    .line 21
    .line 22
    if-ltz p2, :cond_0

    .line 23
    .line 24
    cmp-long p0, p5, p0

    .line 25
    .line 26
    if-ltz p0, :cond_0

    .line 27
    .line 28
    add-long p0, p3, p5

    .line 29
    .line 30
    const-wide/16 v0, 0x1

    .line 31
    .line 32
    sub-long/2addr p0, v0

    .line 33
    int-to-long v0, p7

    .line 34
    cmp-long p0, p0, v0

    .line 35
    .line 36
    if-gez p0, :cond_0

    .line 37
    .line 38
    return-void

    .line 39
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 40
    .line 41
    invoke-static {p3, p4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    const/4 p2, 0x4

    .line 46
    new-array p2, p2, [Ljava/lang/Object;

    .line 47
    .line 48
    const/4 v0, 0x0

    .line 49
    aput-object p1, p2, v0

    .line 50
    .line 51
    invoke-static {p3, p4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    const/4 p3, 0x1

    .line 56
    aput-object p1, p2, p3

    .line 57
    .line 58
    invoke-static {p5, p6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    const/4 p3, 0x2

    .line 63
    aput-object p1, p2, p3

    .line 64
    .line 65
    invoke-static {p7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    const/4 p3, 0x3

    .line 70
    aput-object p1, p2, p3

    .line 71
    .line 72
    const-string p1, "offset and length interval [%d, %d + %d) is not within array size interval [0, %d)"

    .line 73
    .line 74
    invoke-static {p1, p2}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    throw p0
.end method


# virtual methods
.method public abstract a(Lj$/util/Spliterator;JJ)Lj$/util/stream/e4;
.end method

.method public synthetic accept(D)V
    .locals 0

    .line 1
    invoke-static {}, Lj$/util/stream/l4;->c()V

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x0

    .line 5
    throw p0
.end method

.method public synthetic accept(I)V
    .locals 0

    .line 6
    invoke-static {}, Lj$/util/stream/l4;->k()V

    const/4 p0, 0x0

    throw p0
.end method

.method public synthetic accept(J)V
    .locals 0

    .line 7
    invoke-static {}, Lj$/util/stream/l4;->l()V

    const/4 p0, 0x0

    throw p0
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final c(J)V
    .locals 2

    .line 1
    iget-wide v0, p0, Lj$/util/stream/e4;->e:J

    .line 2
    .line 3
    cmp-long p1, p1, v0

    .line 4
    .line 5
    if-gtz p1, :cond_0

    .line 6
    .line 7
    iget-wide p1, p0, Lj$/util/stream/e4;->d:J

    .line 8
    .line 9
    long-to-int p1, p1

    .line 10
    iput p1, p0, Lj$/util/stream/e4;->f:I

    .line 11
    .line 12
    long-to-int p2, v0

    .line 13
    add-int/2addr p1, p2

    .line 14
    iput p1, p0, Lj$/util/stream/e4;->g:I

    .line 15
    .line 16
    return-void

    .line 17
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 18
    .line 19
    const-string p1, "size passed to Sink.begin exceeds array length"

    .line 20
    .line 21
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    throw p0
.end method

.method public final compute()V
    .locals 8

    .line 1
    iget-object v1, p0, Lj$/util/stream/e4;->a:Lj$/util/Spliterator;

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    :goto_0
    invoke-interface {v1}, Lj$/util/Spliterator;->estimateSize()J

    .line 5
    .line 6
    .line 7
    move-result-wide v2

    .line 8
    iget-wide v4, v0, Lj$/util/stream/e4;->c:J

    .line 9
    .line 10
    cmp-long p0, v2, v4

    .line 11
    .line 12
    if-lez p0, :cond_0

    .line 13
    .line 14
    invoke-interface {v1}, Lj$/util/Spliterator;->trySplit()Lj$/util/Spliterator;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    if-eqz v3, :cond_0

    .line 19
    .line 20
    const/4 p0, 0x1

    .line 21
    invoke-virtual {v0, p0}, Ljava/util/concurrent/CountedCompleter;->setPendingCount(I)V

    .line 22
    .line 23
    .line 24
    invoke-interface {v3}, Lj$/util/Spliterator;->estimateSize()J

    .line 25
    .line 26
    .line 27
    move-result-wide v6

    .line 28
    iget-wide v4, v0, Lj$/util/stream/e4;->d:J

    .line 29
    .line 30
    move-object v2, v0

    .line 31
    invoke-virtual/range {v2 .. v7}, Lj$/util/stream/e4;->a(Lj$/util/Spliterator;JJ)Lj$/util/stream/e4;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-virtual {p0}, Ljava/util/concurrent/ForkJoinTask;->fork()Ljava/util/concurrent/ForkJoinTask;

    .line 36
    .line 37
    .line 38
    iget-wide v2, v0, Lj$/util/stream/e4;->d:J

    .line 39
    .line 40
    add-long/2addr v2, v6

    .line 41
    iget-wide v4, v0, Lj$/util/stream/e4;->e:J

    .line 42
    .line 43
    sub-long/2addr v4, v6

    .line 44
    invoke-virtual/range {v0 .. v5}, Lj$/util/stream/e4;->a(Lj$/util/Spliterator;JJ)Lj$/util/stream/e4;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    goto :goto_0

    .line 49
    :cond_0
    iget-object p0, v0, Lj$/util/stream/e4;->b:Lj$/util/stream/a;

    .line 50
    .line 51
    invoke-virtual {p0, v1, v0}, Lj$/util/stream/a;->M(Lj$/util/Spliterator;Lj$/util/stream/d6;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {v0}, Ljava/util/concurrent/CountedCompleter;->propagateCompletion()V

    .line 55
    .line 56
    .line 57
    return-void
.end method

.method public final end()V
    .locals 0

    .line 1
    return-void
.end method

.method public final f()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
