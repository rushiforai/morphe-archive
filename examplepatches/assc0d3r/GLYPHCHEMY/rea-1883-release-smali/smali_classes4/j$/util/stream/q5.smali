.class public final Lj$/util/stream/q5;
.super Lj$/util/stream/z5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic b:B

.field public c:Z

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lj$/util/stream/d6;Ljava/util/function/Function;)V
    .locals 1

    const/4 v0, 0x0

    iput-byte v0, p0, Lj$/util/stream/q5;->b:B

    .line 13
    iput-object p2, p0, Lj$/util/stream/q5;->d:Ljava/lang/Object;

    invoke-direct {p0, p1}, Lj$/util/stream/z5;-><init>(Lj$/util/stream/d6;)V

    return-void
.end method

.method public constructor <init>(Lj$/util/stream/d6;Ljava/util/function/Predicate;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-byte v0, p0, Lj$/util/stream/q5;->b:B

    .line 3
    .line 4
    iput-object p2, p0, Lj$/util/stream/q5;->d:Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {p0, p1}, Lj$/util/stream/z5;-><init>(Lj$/util/stream/d6;)V

    .line 7
    .line 8
    .line 9
    const/4 p1, 0x1

    .line 10
    iput-boolean p1, p0, Lj$/util/stream/q5;->c:Z

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget-byte v0, p0, Lj$/util/stream/q5;->b:B

    .line 2
    .line 3
    iget-object v1, p0, Lj$/util/stream/z5;->a:Lj$/util/stream/d6;

    .line 4
    .line 5
    iget-object v2, p0, Lj$/util/stream/q5;->d:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Lj$/util/stream/q5;->c:Z

    .line 10
    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    check-cast v2, Ljava/util/function/Predicate;

    .line 14
    .line 15
    invoke-interface {v2, p1}, Ljava/util/function/Predicate;->test(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    iput-boolean v0, p0, Lj$/util/stream/q5;->c:Z

    .line 20
    .line 21
    if-eqz v0, :cond_3

    .line 22
    .line 23
    invoke-interface {v1, p1}, Ljava/util/function/Consumer;->accept(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    goto :goto_3

    .line 27
    :cond_0
    check-cast v2, Ljava/util/function/Function;

    .line 28
    .line 29
    invoke-interface {v2, p1}, Ljava/util/function/Function;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p1

    .line 33
    check-cast p1, Lj$/util/stream/Stream;

    .line 34
    .line 35
    if-eqz p1, :cond_2

    .line 36
    .line 37
    :try_start_0
    iget-boolean p0, p0, Lj$/util/stream/q5;->c:Z

    .line 38
    .line 39
    if-nez p0, :cond_1

    .line 40
    .line 41
    invoke-interface {p1}, Lj$/util/stream/BaseStream;->sequential()Lj$/util/stream/BaseStream;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Lj$/util/stream/Stream;

    .line 46
    .line 47
    invoke-interface {p0, v1}, Lj$/util/stream/Stream;->forEach(Ljava/util/function/Consumer;)V

    .line 48
    .line 49
    .line 50
    goto :goto_2

    .line 51
    :cond_1
    invoke-interface {p1}, Lj$/util/stream/BaseStream;->sequential()Lj$/util/stream/BaseStream;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Lj$/util/stream/Stream;

    .line 56
    .line 57
    invoke-interface {p0}, Lj$/util/stream/BaseStream;->spliterator()Lj$/util/Spliterator;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    :goto_0
    invoke-interface {v1}, Lj$/util/stream/d6;->f()Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-nez v0, :cond_2

    .line 66
    .line 67
    invoke-interface {p0, v1}, Lj$/util/Spliterator;->tryAdvance(Ljava/util/function/Consumer;)Z

    .line 68
    .line 69
    .line 70
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 71
    if-eqz v0, :cond_2

    .line 72
    .line 73
    goto :goto_0

    .line 74
    :catchall_0
    move-exception p0

    .line 75
    :try_start_1
    invoke-interface {p1}, Lj$/util/stream/BaseStream;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 76
    .line 77
    .line 78
    goto :goto_1

    .line 79
    :catchall_1
    move-exception p1

    .line 80
    invoke-virtual {p0, p1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 81
    .line 82
    .line 83
    :goto_1
    throw p0

    .line 84
    :cond_2
    :goto_2
    if-eqz p1, :cond_3

    .line 85
    .line 86
    invoke-interface {p1}, Lj$/util/stream/BaseStream;->close()V

    .line 87
    .line 88
    .line 89
    :cond_3
    :goto_3
    return-void
.end method

.method public final c(J)V
    .locals 0

    .line 1
    iget-byte p1, p0, Lj$/util/stream/q5;->b:B

    .line 2
    .line 3
    iget-object p0, p0, Lj$/util/stream/z5;->a:Lj$/util/stream/d6;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    const-wide/16 p1, -0x1

    .line 8
    .line 9
    invoke-interface {p0, p1, p2}, Lj$/util/stream/d6;->c(J)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const-wide/16 p1, -0x1

    .line 14
    .line 15
    invoke-interface {p0, p1, p2}, Lj$/util/stream/d6;->c(J)V

    .line 16
    .line 17
    .line 18
    :goto_0
    return-void
.end method

.method public final f()Z
    .locals 1

    .line 1
    iget-byte v0, p0, Lj$/util/stream/q5;->b:B

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v0, p0, Lj$/util/stream/q5;->c:Z

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lj$/util/stream/z5;->a:Lj$/util/stream/d6;

    .line 10
    .line 11
    invoke-interface {p0}, Lj$/util/stream/d6;->f()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-nez p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    const/4 v0, 0x1

    .line 22
    iput-boolean v0, p0, Lj$/util/stream/q5;->c:Z

    .line 23
    .line 24
    iget-object p0, p0, Lj$/util/stream/z5;->a:Lj$/util/stream/d6;

    .line 25
    .line 26
    invoke-interface {p0}, Lj$/util/stream/d6;->f()Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    :goto_0
    return p0
.end method
