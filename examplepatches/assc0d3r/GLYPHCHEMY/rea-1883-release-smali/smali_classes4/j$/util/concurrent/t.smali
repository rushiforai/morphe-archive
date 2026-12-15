.class public final Lj$/util/concurrent/t;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/util/Spliterator;


# instance fields
.field public a:Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

.field public b:I

.field public c:Z

.field public final synthetic d:Lj$/util/concurrent/ConcurrentLinkedQueue;


# direct methods
.method public constructor <init>(Lj$/util/concurrent/ConcurrentLinkedQueue;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lj$/util/concurrent/t;->d:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lj$/util/concurrent/ConcurrentLinkedQueue$Node;
    .locals 2

    .line 1
    iget-object v0, p0, Lj$/util/concurrent/t;->a:Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-boolean v1, p0, Lj$/util/concurrent/t;->c:Z

    .line 6
    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Lj$/util/concurrent/t;->d:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 10
    .line 11
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;->b()Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iput-object v0, p0, Lj$/util/concurrent/t;->a:Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 16
    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    const/4 v1, 0x1

    .line 20
    iput-boolean v1, p0, Lj$/util/concurrent/t;->c:Z

    .line 21
    .line 22
    :cond_0
    return-object v0
.end method

.method public final characteristics()I
    .locals 0

    .line 1
    const/16 p0, 0x1110

    .line 2
    .line 3
    return p0
.end method

.method public final estimateSize()J
    .locals 2

    .line 1
    const-wide v0, 0x7fffffffffffffffL

    .line 2
    .line 3
    .line 4
    .line 5
    .line 6
    return-wide v0
.end method

.method public final forEachRemaining(Ljava/util/function/Consumer;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lj$/util/concurrent/t;->a()Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    iput-object v1, p0, Lj$/util/concurrent/t;->a:Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 12
    .line 13
    const/4 v1, 0x1

    .line 14
    iput-boolean v1, p0, Lj$/util/concurrent/t;->c:Z

    .line 15
    .line 16
    iget-object p0, p0, Lj$/util/concurrent/t;->d:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 17
    .line 18
    invoke-virtual {p0, p1, v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;->c(Ljava/util/function/Consumer;Lj$/util/concurrent/ConcurrentLinkedQueue$Node;)V

    .line 19
    .line 20
    .line 21
    :cond_0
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
    .locals 3

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lj$/util/concurrent/t;->a()Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-eqz v0, :cond_3

    .line 9
    .line 10
    :goto_0
    iget-object v1, v0, Lj$/util/concurrent/ConcurrentLinkedQueue$Node;->item:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object v2, v0, Lj$/util/concurrent/ConcurrentLinkedQueue$Node;->next:Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 13
    .line 14
    if-ne v0, v2, :cond_0

    .line 15
    .line 16
    iget-object v0, p0, Lj$/util/concurrent/t;->d:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 17
    .line 18
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;->b()Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    goto :goto_1

    .line 23
    :cond_0
    move-object v0, v2

    .line 24
    :goto_1
    if-nez v1, :cond_1

    .line 25
    .line 26
    if-eqz v0, :cond_1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    iput-object v0, p0, Lj$/util/concurrent/t;->a:Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    if-nez v0, :cond_2

    .line 33
    .line 34
    iput-boolean v2, p0, Lj$/util/concurrent/t;->c:Z

    .line 35
    .line 36
    :cond_2
    if-eqz v1, :cond_3

    .line 37
    .line 38
    invoke-interface {p1, v1}, Ljava/util/function/Consumer;->accept(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_2

    .line 42
    :cond_3
    const/4 v2, 0x0

    .line 43
    :goto_2
    return v2
.end method

.method public final trySplit()Lj$/util/Spliterator;
    .locals 10

    .line 1
    invoke-virtual {p0}, Lj$/util/concurrent/t;->a()Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_5

    .line 7
    .line 8
    iget-object v2, v0, Lj$/util/concurrent/ConcurrentLinkedQueue$Node;->next:Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 9
    .line 10
    if-eqz v2, :cond_5

    .line 11
    .line 12
    iget v3, p0, Lj$/util/concurrent/t;->b:I

    .line 13
    .line 14
    const/4 v4, 0x1

    .line 15
    add-int/2addr v3, v4

    .line 16
    const/high16 v5, 0x2000000

    .line 17
    .line 18
    invoke-static {v3, v5}, Ljava/lang/Math;->min(II)I

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    iput v3, p0, Lj$/util/concurrent/t;->b:I

    .line 23
    .line 24
    const/4 v5, 0x0

    .line 25
    move-object v6, v1

    .line 26
    move v7, v5

    .line 27
    :goto_0
    iget-object v8, v0, Lj$/util/concurrent/ConcurrentLinkedQueue$Node;->item:Ljava/lang/Object;

    .line 28
    .line 29
    if-eqz v8, :cond_1

    .line 30
    .line 31
    if-nez v6, :cond_0

    .line 32
    .line 33
    new-array v6, v3, [Ljava/lang/Object;

    .line 34
    .line 35
    :cond_0
    add-int/lit8 v9, v7, 0x1

    .line 36
    .line 37
    aput-object v8, v6, v7

    .line 38
    .line 39
    move v7, v9

    .line 40
    :cond_1
    if-ne v0, v2, :cond_2

    .line 41
    .line 42
    iget-object v0, p0, Lj$/util/concurrent/t;->d:Lj$/util/concurrent/ConcurrentLinkedQueue;

    .line 43
    .line 44
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentLinkedQueue;->b()Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    goto :goto_1

    .line 49
    :cond_2
    move-object v0, v2

    .line 50
    :goto_1
    if-eqz v0, :cond_3

    .line 51
    .line 52
    iget-object v2, v0, Lj$/util/concurrent/ConcurrentLinkedQueue$Node;->next:Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 53
    .line 54
    if-eqz v2, :cond_3

    .line 55
    .line 56
    if-ge v7, v3, :cond_3

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_3
    iput-object v0, p0, Lj$/util/concurrent/t;->a:Lj$/util/concurrent/ConcurrentLinkedQueue$Node;

    .line 60
    .line 61
    if-nez v0, :cond_4

    .line 62
    .line 63
    iput-boolean v4, p0, Lj$/util/concurrent/t;->c:Z

    .line 64
    .line 65
    :cond_4
    if-eqz v7, :cond_5

    .line 66
    .line 67
    const/16 p0, 0x1110

    .line 68
    .line 69
    invoke-static {v6, v5, v7, p0}, Lj$/util/Spliterators;->b([Ljava/lang/Object;III)Lj$/util/i1;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    :cond_5
    return-object v1
.end method
