.class public final Lj$/util/stream/f6;
.super Lj$/util/stream/u5;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic m:J

.field public final synthetic n:J


# direct methods
.method public constructor <init>(Lj$/util/stream/v5;IJJ)V
    .locals 0

    .line 1
    iput-wide p3, p0, Lj$/util/stream/f6;->m:J

    .line 2
    .line 3
    iput-wide p5, p0, Lj$/util/stream/f6;->n:J

    .line 4
    .line 5
    const/4 p3, 0x0

    .line 6
    invoke-direct {p0, p1, p2, p3}, Lj$/util/stream/u5;-><init>(Lj$/util/stream/a;IB)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;
    .locals 14

    .line 1
    move-object/from16 v4, p3

    .line 2
    .line 3
    invoke-virtual/range {p1 .. p2}, Lj$/util/stream/a;->B(Lj$/util/Spliterator;)J

    .line 4
    .line 5
    .line 6
    move-result-wide v0

    .line 7
    const-wide/16 v5, 0x0

    .line 8
    .line 9
    cmp-long v3, v0, v5

    .line 10
    .line 11
    const/4 v7, 0x1

    .line 12
    if-lez v3, :cond_1

    .line 13
    .line 14
    const/16 v3, 0x4000

    .line 15
    .line 16
    move-object/from16 v9, p2

    .line 17
    .line 18
    invoke-interface {v9, v3}, Lj$/util/Spliterator;->hasCharacteristics(I)Z

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    if-eqz v3, :cond_1

    .line 23
    .line 24
    move-object v0, p1

    .line 25
    :goto_0
    iget v1, v0, Lj$/util/stream/a;->e:I

    .line 26
    .line 27
    if-lez v1, :cond_0

    .line 28
    .line 29
    iget-object v0, v0, Lj$/util/stream/a;->b:Lj$/util/stream/a;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-virtual {v0}, Lj$/util/stream/a;->D()Lj$/util/stream/u7;

    .line 33
    .line 34
    .line 35
    move-result-object v8

    .line 36
    iget-wide v10, p0, Lj$/util/stream/f6;->m:J

    .line 37
    .line 38
    iget-wide v12, p0, Lj$/util/stream/f6;->n:J

    .line 39
    .line 40
    invoke-static/range {v8 .. v13}, Lj$/util/stream/o6;->h(Lj$/util/stream/u7;Lj$/util/Spliterator;JJ)Lj$/util/Spliterator;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-static {p1, p0, v7, v4}, Lj$/util/stream/l4;->y(Lj$/util/stream/a;Lj$/util/Spliterator;ZLjava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    goto :goto_2

    .line 49
    :cond_1
    sget-object v3, Lj$/util/stream/t7;->ORDERED:Lj$/util/stream/t7;

    .line 50
    .line 51
    iget v8, p1, Lj$/util/stream/a;->f:I

    .line 52
    .line 53
    invoke-virtual {v3, v8}, Lj$/util/stream/t7;->k(I)Z

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    if-nez v3, :cond_4

    .line 58
    .line 59
    invoke-virtual/range {p1 .. p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 60
    .line 61
    .line 62
    move-result-object v9

    .line 63
    iget-wide v2, p0, Lj$/util/stream/f6;->m:J

    .line 64
    .line 65
    cmp-long v8, v2, v0

    .line 66
    .line 67
    iget-wide v10, p0, Lj$/util/stream/f6;->n:J

    .line 68
    .line 69
    if-gtz v8, :cond_3

    .line 70
    .line 71
    cmp-long v8, v10, v5

    .line 72
    .line 73
    sub-long/2addr v0, v2

    .line 74
    if-ltz v8, :cond_2

    .line 75
    .line 76
    invoke-static {v10, v11, v0, v1}, Ljava/lang/Math;->min(JJ)J

    .line 77
    .line 78
    .line 79
    move-result-wide v0

    .line 80
    :cond_2
    move-wide v10, v0

    .line 81
    move-wide v12, v10

    .line 82
    move-wide v10, v5

    .line 83
    goto :goto_1

    .line 84
    :cond_3
    move-wide v12, v10

    .line 85
    move-wide v10, v2

    .line 86
    :goto_1
    new-instance v8, Lj$/util/stream/t8;

    .line 87
    .line 88
    invoke-direct/range {v8 .. v13}, Lj$/util/stream/v8;-><init>(Lj$/util/Spliterator;JJ)V

    .line 89
    .line 90
    .line 91
    invoke-static {p0, v8, v7, v4}, Lj$/util/stream/l4;->y(Lj$/util/stream/a;Lj$/util/Spliterator;ZLjava/util/function/IntFunction;)Lj$/util/stream/s2;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_2

    .line 96
    :cond_4
    new-instance v0, Lj$/util/stream/n6;

    .line 97
    .line 98
    iget-wide v5, p0, Lj$/util/stream/f6;->m:J

    .line 99
    .line 100
    iget-wide v7, p0, Lj$/util/stream/f6;->n:J

    .line 101
    .line 102
    move-object v1, p0

    .line 103
    move-object v2, p1

    .line 104
    move-object/from16 v3, p2

    .line 105
    .line 106
    invoke-direct/range {v0 .. v8}, Lj$/util/stream/n6;-><init>(Lj$/util/stream/a;Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;JJ)V

    .line 107
    .line 108
    .line 109
    invoke-virtual {v0}, Ljava/util/concurrent/ForkJoinTask;->invoke()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    check-cast p0, Lj$/util/stream/s2;

    .line 114
    .line 115
    :goto_2
    return-object p0
.end method

.method public final G(Lj$/util/stream/a;Lj$/util/Spliterator;)Lj$/util/Spliterator;
    .locals 13

    .line 1
    invoke-virtual {p1, p2}, Lj$/util/stream/a;->B(Lj$/util/Spliterator;)J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-wide/16 v2, 0x0

    .line 6
    .line 7
    cmp-long v4, v0, v2

    .line 8
    .line 9
    iget-wide v5, p0, Lj$/util/stream/f6;->n:J

    .line 10
    .line 11
    if-lez v4, :cond_0

    .line 12
    .line 13
    const/16 v4, 0x4000

    .line 14
    .line 15
    invoke-interface {p2, v4}, Lj$/util/Spliterator;->hasCharacteristics(I)Z

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    if-eqz v4, :cond_0

    .line 20
    .line 21
    new-instance v7, Lj$/util/stream/n8;

    .line 22
    .line 23
    invoke-virtual {p1, p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 24
    .line 25
    .line 26
    move-result-object v8

    .line 27
    iget-wide v9, p0, Lj$/util/stream/f6;->m:J

    .line 28
    .line 29
    invoke-static {v9, v10, v5, v6}, Lj$/util/stream/o6;->b(JJ)J

    .line 30
    .line 31
    .line 32
    move-result-wide v11

    .line 33
    invoke-direct/range {v7 .. v12}, Lj$/util/stream/n8;-><init>(Lj$/util/Spliterator;JJ)V

    .line 34
    .line 35
    .line 36
    goto :goto_2

    .line 37
    :cond_0
    sget-object v4, Lj$/util/stream/t7;->ORDERED:Lj$/util/stream/t7;

    .line 38
    .line 39
    iget v7, p1, Lj$/util/stream/a;->f:I

    .line 40
    .line 41
    invoke-virtual {v4, v7}, Lj$/util/stream/t7;->k(I)Z

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    if-nez v4, :cond_3

    .line 46
    .line 47
    invoke-virtual {p1, p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 48
    .line 49
    .line 50
    move-result-object v8

    .line 51
    iget-wide p0, p0, Lj$/util/stream/f6;->m:J

    .line 52
    .line 53
    cmp-long p2, p0, v0

    .line 54
    .line 55
    if-gtz p2, :cond_2

    .line 56
    .line 57
    cmp-long p2, v5, v2

    .line 58
    .line 59
    sub-long/2addr v0, p0

    .line 60
    if-ltz p2, :cond_1

    .line 61
    .line 62
    invoke-static {v5, v6, v0, v1}, Ljava/lang/Math;->min(JJ)J

    .line 63
    .line 64
    .line 65
    move-result-wide p0

    .line 66
    move-wide v5, p0

    .line 67
    goto :goto_0

    .line 68
    :cond_1
    move-wide v5, v0

    .line 69
    :goto_0
    move-wide v9, v2

    .line 70
    goto :goto_1

    .line 71
    :cond_2
    move-wide v9, p0

    .line 72
    :goto_1
    move-wide v11, v5

    .line 73
    new-instance v7, Lj$/util/stream/t8;

    .line 74
    .line 75
    invoke-direct/range {v7 .. v12}, Lj$/util/stream/v8;-><init>(Lj$/util/Spliterator;JJ)V

    .line 76
    .line 77
    .line 78
    goto :goto_2

    .line 79
    :cond_3
    new-instance v0, Lj$/util/stream/n6;

    .line 80
    .line 81
    new-instance v4, Lj$/util/stream/c1;

    .line 82
    .line 83
    const/16 v1, 0x19

    .line 84
    .line 85
    invoke-direct {v4, v1}, Lj$/util/stream/c1;-><init>(B)V

    .line 86
    .line 87
    .line 88
    iget-wide v5, p0, Lj$/util/stream/f6;->m:J

    .line 89
    .line 90
    iget-wide v7, p0, Lj$/util/stream/f6;->n:J

    .line 91
    .line 92
    move-object v1, p0

    .line 93
    move-object v2, p1

    .line 94
    move-object v3, p2

    .line 95
    invoke-direct/range {v0 .. v8}, Lj$/util/stream/n6;-><init>(Lj$/util/stream/a;Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;JJ)V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v0}, Ljava/util/concurrent/ForkJoinTask;->invoke()Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    check-cast p0, Lj$/util/stream/s2;

    .line 103
    .line 104
    invoke-interface {p0}, Lj$/util/stream/s2;->spliterator()Lj$/util/Spliterator;

    .line 105
    .line 106
    .line 107
    move-result-object v7

    .line 108
    :goto_2
    return-object v7
.end method

.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 6

    .line 1
    new-instance v0, Lj$/util/stream/e6;

    .line 2
    .line 3
    iget-wide v2, p0, Lj$/util/stream/f6;->m:J

    .line 4
    .line 5
    iget-wide v4, p0, Lj$/util/stream/f6;->n:J

    .line 6
    .line 7
    move-object v1, p2

    .line 8
    invoke-direct/range {v0 .. v5}, Lj$/util/stream/e6;-><init>(Lj$/util/stream/d6;JJ)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method
