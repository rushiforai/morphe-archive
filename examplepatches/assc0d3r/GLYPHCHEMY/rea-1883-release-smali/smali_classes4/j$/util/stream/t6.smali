.class public final Lj$/util/stream/t6;
.super Lj$/util/stream/p6;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public c:Lj$/util/stream/h7;


# virtual methods
.method public final accept(D)V
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/util/stream/t6;->c:Lj$/util/stream/h7;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lj$/util/stream/h7;->accept(D)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final c(J)V
    .locals 2

    .line 1
    const-wide/32 v0, 0x7ffffff7

    .line 2
    .line 3
    .line 4
    cmp-long v0, p1, v0

    .line 5
    .line 6
    if-gez v0, :cond_1

    .line 7
    .line 8
    const-wide/16 v0, 0x0

    .line 9
    .line 10
    cmp-long v0, p1, v0

    .line 11
    .line 12
    if-lez v0, :cond_0

    .line 13
    .line 14
    new-instance v0, Lj$/util/stream/h7;

    .line 15
    .line 16
    long-to-int p1, p1

    .line 17
    invoke-direct {v0, p1}, Lj$/util/stream/n7;-><init>(I)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    new-instance v0, Lj$/util/stream/h7;

    .line 22
    .line 23
    invoke-direct {v0}, Lj$/util/stream/n7;-><init>()V

    .line 24
    .line 25
    .line 26
    :goto_0
    iput-object v0, p0, Lj$/util/stream/t6;->c:Lj$/util/stream/h7;

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_1
    const-string p0, "Stream size exceeds max array size"

    .line 30
    .line 31
    invoke-static {p0}, Lj$/time/f;->b(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :goto_1
    return-void
.end method

.method public final end()V
    .locals 7

    .line 1
    iget-object v0, p0, Lj$/util/stream/t6;->c:Lj$/util/stream/h7;

    .line 2
    .line 3
    invoke-virtual {v0}, Lj$/util/stream/n7;->b()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [D

    .line 8
    .line 9
    invoke-static {v0}, Ljava/util/Arrays;->sort([D)V

    .line 10
    .line 11
    .line 12
    array-length v1, v0

    .line 13
    int-to-long v2, v1

    .line 14
    iget-object v4, p0, Lj$/util/stream/w5;->a:Lj$/util/stream/d6;

    .line 15
    .line 16
    invoke-interface {v4, v2, v3}, Lj$/util/stream/d6;->c(J)V

    .line 17
    .line 18
    .line 19
    iget-boolean p0, p0, Lj$/util/stream/p6;->b:Z

    .line 20
    .line 21
    const/4 v2, 0x0

    .line 22
    if-nez p0, :cond_0

    .line 23
    .line 24
    :goto_0
    if-ge v2, v1, :cond_1

    .line 25
    .line 26
    aget-wide v5, v0, v2

    .line 27
    .line 28
    invoke-interface {v4, v5, v6}, Lj$/util/stream/d6;->accept(D)V

    .line 29
    .line 30
    .line 31
    add-int/lit8 v2, v2, 0x1

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    :goto_1
    if-ge v2, v1, :cond_1

    .line 35
    .line 36
    aget-wide v5, v0, v2

    .line 37
    .line 38
    invoke-interface {v4}, Lj$/util/stream/d6;->f()Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    if-nez p0, :cond_1

    .line 43
    .line 44
    invoke-interface {v4, v5, v6}, Lj$/util/stream/d6;->accept(D)V

    .line 45
    .line 46
    .line 47
    add-int/lit8 v2, v2, 0x1

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_1
    invoke-interface {v4}, Lj$/util/stream/d6;->end()V

    .line 51
    .line 52
    .line 53
    return-void
.end method
