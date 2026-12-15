.class public final Lj$/util/stream/j6;
.super Lj$/util/stream/v1;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public final synthetic m:J

.field public final synthetic n:J


# direct methods
.method public constructor <init>(Lj$/util/stream/w1;IJJ)V
    .locals 0

    .line 1
    iput-wide p3, p0, Lj$/util/stream/j6;->m:J

    .line 2
    .line 3
    iput-wide p5, p0, Lj$/util/stream/j6;->n:J

    .line 4
    .line 5
    const/4 p3, 0x0

    .line 6
    invoke-direct {p0, p1, p2, p3}, Lj$/util/stream/v1;-><init>(Lj$/util/stream/a;IB)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final F(Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;)Lj$/util/stream/s2;
    .locals 14

    .line 1
    invoke-virtual/range {p1 .. p2}, Lj$/util/stream/a;->B(Lj$/util/Spliterator;)J

    .line 2
    .line 3
    .line 4
    move-result-wide v3

    .line 5
    const-wide/16 v5, 0x0

    .line 6
    .line 7
    cmp-long v0, v3, v5

    .line 8
    .line 9
    const/4 v7, 0x1

    .line 10
    if-lez v0, :cond_1

    .line 11
    .line 12
    const/16 v0, 0x4000

    .line 13
    .line 14
    move-object/from16 v9, p2

    .line 15
    .line 16
    invoke-interface {v9, v0}, Lj$/util/Spliterator;->hasCharacteristics(I)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    move-object v0, p1

    .line 23
    :goto_0
    iget v3, v0, Lj$/util/stream/a;->e:I

    .line 24
    .line 25
    if-lez v3, :cond_0

    .line 26
    .line 27
    iget-object v0, v0, Lj$/util/stream/a;->b:Lj$/util/stream/a;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    invoke-virtual {v0}, Lj$/util/stream/a;->D()Lj$/util/stream/u7;

    .line 31
    .line 32
    .line 33
    move-result-object v8

    .line 34
    iget-wide v10, p0, Lj$/util/stream/j6;->m:J

    .line 35
    .line 36
    iget-wide v12, p0, Lj$/util/stream/j6;->n:J

    .line 37
    .line 38
    invoke-static/range {v8 .. v13}, Lj$/util/stream/o6;->h(Lj$/util/stream/u7;Lj$/util/Spliterator;JJ)Lj$/util/Spliterator;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    invoke-static {p1, v0, v7}, Lj$/util/stream/l4;->B(Lj$/util/stream/a;Lj$/util/Spliterator;Z)Lj$/util/stream/q2;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    goto :goto_2

    .line 47
    :cond_1
    sget-object v0, Lj$/util/stream/t7;->ORDERED:Lj$/util/stream/t7;

    .line 48
    .line 49
    iget v8, p1, Lj$/util/stream/a;->f:I

    .line 50
    .line 51
    invoke-virtual {v0, v8}, Lj$/util/stream/t7;->k(I)Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-nez v0, :cond_4

    .line 56
    .line 57
    invoke-virtual/range {p1 .. p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    move-object v9, v0

    .line 62
    check-cast v9, Lj$/util/Spliterator$OfLong;

    .line 63
    .line 64
    iget-wide v10, p0, Lj$/util/stream/j6;->m:J

    .line 65
    .line 66
    cmp-long v0, v10, v3

    .line 67
    .line 68
    iget-wide v12, p0, Lj$/util/stream/j6;->n:J

    .line 69
    .line 70
    if-gtz v0, :cond_3

    .line 71
    .line 72
    cmp-long v0, v12, v5

    .line 73
    .line 74
    sub-long/2addr v3, v10

    .line 75
    if-ltz v0, :cond_2

    .line 76
    .line 77
    invoke-static {v12, v13, v3, v4}, Ljava/lang/Math;->min(JJ)J

    .line 78
    .line 79
    .line 80
    move-result-wide v2

    .line 81
    move-wide v12, v2

    .line 82
    goto :goto_1

    .line 83
    :cond_2
    move-wide v12, v3

    .line 84
    :goto_1
    move-wide v10, v5

    .line 85
    :cond_3
    new-instance v8, Lj$/util/stream/r8;

    .line 86
    .line 87
    invoke-direct/range {v8 .. v13}, Lj$/util/stream/v8;-><init>(Lj$/util/Spliterator;JJ)V

    .line 88
    .line 89
    .line 90
    invoke-static {p0, v8, v7}, Lj$/util/stream/l4;->B(Lj$/util/stream/a;Lj$/util/Spliterator;Z)Lj$/util/stream/q2;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    goto :goto_2

    .line 95
    :cond_4
    new-instance v0, Lj$/util/stream/n6;

    .line 96
    .line 97
    iget-wide v5, p0, Lj$/util/stream/j6;->m:J

    .line 98
    .line 99
    iget-wide v7, p0, Lj$/util/stream/j6;->n:J

    .line 100
    .line 101
    move-object v1, p0

    .line 102
    move-object v2, p1

    .line 103
    move-object/from16 v3, p2

    .line 104
    .line 105
    move-object/from16 v4, p3

    .line 106
    .line 107
    invoke-direct/range {v0 .. v8}, Lj$/util/stream/n6;-><init>(Lj$/util/stream/a;Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;JJ)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v0}, Ljava/util/concurrent/ForkJoinTask;->invoke()Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    check-cast v0, Lj$/util/stream/s2;

    .line 115
    .line 116
    :goto_2
    return-object v0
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
    iget-wide v5, p0, Lj$/util/stream/j6;->n:J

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
    new-instance v7, Lj$/util/stream/l8;

    .line 22
    .line 23
    invoke-virtual {p1, p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    move-object v8, p1

    .line 28
    check-cast v8, Lj$/util/Spliterator$OfLong;

    .line 29
    .line 30
    iget-wide v9, p0, Lj$/util/stream/j6;->m:J

    .line 31
    .line 32
    invoke-static {v9, v10, v5, v6}, Lj$/util/stream/o6;->b(JJ)J

    .line 33
    .line 34
    .line 35
    move-result-wide v11

    .line 36
    invoke-direct/range {v7 .. v12}, Lj$/util/stream/m8;-><init>(Lj$/util/a1;JJ)V

    .line 37
    .line 38
    .line 39
    goto :goto_2

    .line 40
    :cond_0
    sget-object v4, Lj$/util/stream/t7;->ORDERED:Lj$/util/stream/t7;

    .line 41
    .line 42
    iget v7, p1, Lj$/util/stream/a;->f:I

    .line 43
    .line 44
    invoke-virtual {v4, v7}, Lj$/util/stream/t7;->k(I)Z

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    if-nez v4, :cond_3

    .line 49
    .line 50
    invoke-virtual {p1, p2}, Lj$/util/stream/a;->O(Lj$/util/Spliterator;)Lj$/util/Spliterator;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    move-object v8, p1

    .line 55
    check-cast v8, Lj$/util/Spliterator$OfLong;

    .line 56
    .line 57
    iget-wide p0, p0, Lj$/util/stream/j6;->m:J

    .line 58
    .line 59
    cmp-long p2, p0, v0

    .line 60
    .line 61
    if-gtz p2, :cond_2

    .line 62
    .line 63
    cmp-long p2, v5, v2

    .line 64
    .line 65
    sub-long/2addr v0, p0

    .line 66
    if-ltz p2, :cond_1

    .line 67
    .line 68
    invoke-static {v5, v6, v0, v1}, Ljava/lang/Math;->min(JJ)J

    .line 69
    .line 70
    .line 71
    move-result-wide p0

    .line 72
    move-wide v5, p0

    .line 73
    goto :goto_0

    .line 74
    :cond_1
    move-wide v5, v0

    .line 75
    :goto_0
    move-wide v9, v2

    .line 76
    goto :goto_1

    .line 77
    :cond_2
    move-wide v9, p0

    .line 78
    :goto_1
    move-wide v11, v5

    .line 79
    new-instance v7, Lj$/util/stream/r8;

    .line 80
    .line 81
    invoke-direct/range {v7 .. v12}, Lj$/util/stream/v8;-><init>(Lj$/util/Spliterator;JJ)V

    .line 82
    .line 83
    .line 84
    goto :goto_2

    .line 85
    :cond_3
    new-instance v0, Lj$/util/stream/n6;

    .line 86
    .line 87
    new-instance v4, Lj$/util/stream/y2;

    .line 88
    .line 89
    const/4 v1, 0x5

    .line 90
    invoke-direct {v4, v1}, Lj$/util/stream/y2;-><init>(B)V

    .line 91
    .line 92
    .line 93
    iget-wide v5, p0, Lj$/util/stream/j6;->m:J

    .line 94
    .line 95
    iget-wide v7, p0, Lj$/util/stream/j6;->n:J

    .line 96
    .line 97
    move-object v1, p0

    .line 98
    move-object v2, p1

    .line 99
    move-object v3, p2

    .line 100
    invoke-direct/range {v0 .. v8}, Lj$/util/stream/n6;-><init>(Lj$/util/stream/a;Lj$/util/stream/a;Lj$/util/Spliterator;Ljava/util/function/IntFunction;JJ)V

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0}, Ljava/util/concurrent/ForkJoinTask;->invoke()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    check-cast p0, Lj$/util/stream/s2;

    .line 108
    .line 109
    invoke-interface {p0}, Lj$/util/stream/s2;->spliterator()Lj$/util/Spliterator;

    .line 110
    .line 111
    .line 112
    move-result-object v7

    .line 113
    :goto_2
    return-object v7
.end method

.method public final I(ILj$/util/stream/d6;)Lj$/util/stream/d6;
    .locals 6

    .line 1
    new-instance v0, Lj$/util/stream/i6;

    .line 2
    .line 3
    iget-wide v2, p0, Lj$/util/stream/j6;->m:J

    .line 4
    .line 5
    iget-wide v4, p0, Lj$/util/stream/j6;->n:J

    .line 6
    .line 7
    move-object v1, p2

    .line 8
    invoke-direct/range {v0 .. v5}, Lj$/util/stream/i6;-><init>(Lj$/util/stream/d6;JJ)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method
