.class public final Lj$/util/stream/a1;
.super Ljava/util/concurrent/CountedCompleter;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"


# instance fields
.field public a:Lj$/util/Spliterator;

.field public b:Lj$/util/stream/a1;

.field public c:Lj$/util/stream/a1;

.field public d:Lj$/util/stream/b1;

.field public volatile e:Z

.field public f:J

.field public final synthetic g:Ljava/util/function/Function;

.field public final synthetic h:Lj$/util/stream/w0;

.field public final synthetic i:Lj$/util/stream/v0;

.field public final synthetic j:Ljava/util/function/BiConsumer;

.field public final synthetic k:Ljava/util/function/Supplier;

.field public final synthetic l:Ljava/util/function/Supplier;

.field public final synthetic m:Ljava/util/function/BinaryOperator;

.field public final synthetic n:Ljava/util/function/BinaryOperator;

.field public final synthetic o:Lj$/util/stream/g1;


# direct methods
.method public constructor <init>(Lj$/util/stream/g1;Lj$/util/Spliterator;Ljava/util/function/Function;Lj$/util/stream/w0;Lj$/util/stream/v0;Ljava/util/function/BiConsumer;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/BinaryOperator;Ljava/util/function/BinaryOperator;)V
    .locals 0

    .line 1
    iput-object p3, p0, Lj$/util/stream/a1;->g:Ljava/util/function/Function;

    iput-object p4, p0, Lj$/util/stream/a1;->h:Lj$/util/stream/w0;

    iput-object p5, p0, Lj$/util/stream/a1;->i:Lj$/util/stream/v0;

    iput-object p6, p0, Lj$/util/stream/a1;->j:Ljava/util/function/BiConsumer;

    iput-object p7, p0, Lj$/util/stream/a1;->k:Ljava/util/function/Supplier;

    iput-object p8, p0, Lj$/util/stream/a1;->l:Ljava/util/function/Supplier;

    iput-object p9, p0, Lj$/util/stream/a1;->m:Ljava/util/function/BinaryOperator;

    iput-object p10, p0, Lj$/util/stream/a1;->n:Ljava/util/function/BinaryOperator;

    iput-object p1, p0, Lj$/util/stream/a1;->o:Lj$/util/stream/g1;

    const/4 p1, 0x0

    .line 2
    invoke-direct {p0, p1}, Ljava/util/concurrent/CountedCompleter;-><init>(Ljava/util/concurrent/CountedCompleter;)V

    const-wide/16 p3, 0x0

    .line 3
    iput-wide p3, p0, Lj$/util/stream/a1;->f:J

    .line 4
    iput-object p2, p0, Lj$/util/stream/a1;->a:Lj$/util/Spliterator;

    return-void
.end method

.method public constructor <init>(Lj$/util/stream/g1;Lj$/util/stream/a1;Lj$/util/Spliterator;Ljava/util/function/Function;Lj$/util/stream/w0;Lj$/util/stream/v0;Ljava/util/function/BiConsumer;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/BinaryOperator;Ljava/util/function/BinaryOperator;)V
    .locals 0

    .line 5
    iput-object p4, p0, Lj$/util/stream/a1;->g:Ljava/util/function/Function;

    iput-object p5, p0, Lj$/util/stream/a1;->h:Lj$/util/stream/w0;

    iput-object p6, p0, Lj$/util/stream/a1;->i:Lj$/util/stream/v0;

    iput-object p7, p0, Lj$/util/stream/a1;->j:Ljava/util/function/BiConsumer;

    iput-object p8, p0, Lj$/util/stream/a1;->k:Ljava/util/function/Supplier;

    iput-object p9, p0, Lj$/util/stream/a1;->l:Ljava/util/function/Supplier;

    iput-object p10, p0, Lj$/util/stream/a1;->m:Ljava/util/function/BinaryOperator;

    iput-object p11, p0, Lj$/util/stream/a1;->n:Ljava/util/function/BinaryOperator;

    iput-object p1, p0, Lj$/util/stream/a1;->o:Lj$/util/stream/g1;

    .line 6
    invoke-direct {p0, p2}, Ljava/util/concurrent/CountedCompleter;-><init>(Ljava/util/concurrent/CountedCompleter;)V

    .line 7
    iget-wide p1, p2, Lj$/util/stream/a1;->f:J

    iput-wide p1, p0, Lj$/util/stream/a1;->f:J

    .line 8
    iput-object p3, p0, Lj$/util/stream/a1;->a:Lj$/util/Spliterator;

    return-void
.end method


# virtual methods
.method public final compute()V
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lj$/util/stream/a1;->a:Lj$/util/Spliterator;

    .line 4
    .line 5
    invoke-interface {v1}, Lj$/util/Spliterator;->estimateSize()J

    .line 6
    .line 7
    .line 8
    move-result-wide v2

    .line 9
    iget-wide v4, v0, Lj$/util/stream/a1;->f:J

    .line 10
    .line 11
    const-wide/16 v6, 0x0

    .line 12
    .line 13
    cmp-long v6, v4, v6

    .line 14
    .line 15
    if-nez v6, :cond_0

    .line 16
    .line 17
    invoke-static {v2, v3}, Lj$/util/stream/d;->g(J)J

    .line 18
    .line 19
    .line 20
    move-result-wide v4

    .line 21
    iput-wide v4, v0, Lj$/util/stream/a1;->f:J

    .line 22
    .line 23
    :cond_0
    const/4 v6, 0x0

    .line 24
    move-object v8, v0

    .line 25
    move-object v9, v1

    .line 26
    move v1, v6

    .line 27
    :goto_0
    iget-boolean v6, v8, Lj$/util/stream/a1;->e:Z

    .line 28
    .line 29
    if-nez v6, :cond_1

    .line 30
    .line 31
    invoke-virtual {v8}, Ljava/util/concurrent/CountedCompleter;->getCompleter()Ljava/util/concurrent/CountedCompleter;

    .line 32
    .line 33
    .line 34
    move-result-object v7

    .line 35
    check-cast v7, Lj$/util/stream/a1;

    .line 36
    .line 37
    :goto_1
    if-nez v6, :cond_1

    .line 38
    .line 39
    if-eqz v7, :cond_1

    .line 40
    .line 41
    iget-boolean v6, v7, Lj$/util/stream/a1;->e:Z

    .line 42
    .line 43
    invoke-virtual {v7}, Ljava/util/concurrent/CountedCompleter;->getCompleter()Ljava/util/concurrent/CountedCompleter;

    .line 44
    .line 45
    .line 46
    move-result-object v7

    .line 47
    check-cast v7, Lj$/util/stream/a1;

    .line 48
    .line 49
    goto :goto_1

    .line 50
    :cond_1
    if-nez v6, :cond_3

    .line 51
    .line 52
    cmp-long v2, v2, v4

    .line 53
    .line 54
    if-lez v2, :cond_3

    .line 55
    .line 56
    invoke-interface {v9}, Lj$/util/Spliterator;->trySplit()Lj$/util/Spliterator;

    .line 57
    .line 58
    .line 59
    move-result-object v13

    .line 60
    if-eqz v13, :cond_3

    .line 61
    .line 62
    new-instance v10, Lj$/util/stream/a1;

    .line 63
    .line 64
    iget-object v11, v0, Lj$/util/stream/a1;->o:Lj$/util/stream/g1;

    .line 65
    .line 66
    iget-object v14, v0, Lj$/util/stream/a1;->g:Ljava/util/function/Function;

    .line 67
    .line 68
    iget-object v15, v0, Lj$/util/stream/a1;->h:Lj$/util/stream/w0;

    .line 69
    .line 70
    iget-object v2, v0, Lj$/util/stream/a1;->i:Lj$/util/stream/v0;

    .line 71
    .line 72
    iget-object v3, v0, Lj$/util/stream/a1;->j:Ljava/util/function/BiConsumer;

    .line 73
    .line 74
    iget-object v6, v0, Lj$/util/stream/a1;->k:Ljava/util/function/Supplier;

    .line 75
    .line 76
    iget-object v12, v0, Lj$/util/stream/a1;->l:Ljava/util/function/Supplier;

    .line 77
    .line 78
    iget-object v7, v0, Lj$/util/stream/a1;->m:Ljava/util/function/BinaryOperator;

    .line 79
    .line 80
    move/from16 v22, v1

    .line 81
    .line 82
    iget-object v1, v0, Lj$/util/stream/a1;->n:Ljava/util/function/BinaryOperator;

    .line 83
    .line 84
    move-object/from16 v21, v1

    .line 85
    .line 86
    move-object/from16 v16, v2

    .line 87
    .line 88
    move-object/from16 v17, v3

    .line 89
    .line 90
    move-object/from16 v18, v6

    .line 91
    .line 92
    move-object/from16 v20, v7

    .line 93
    .line 94
    move-object/from16 v19, v12

    .line 95
    .line 96
    move-object v12, v8

    .line 97
    invoke-direct/range {v10 .. v21}, Lj$/util/stream/a1;-><init>(Lj$/util/stream/g1;Lj$/util/stream/a1;Lj$/util/Spliterator;Ljava/util/function/Function;Lj$/util/stream/w0;Lj$/util/stream/v0;Ljava/util/function/BiConsumer;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/BinaryOperator;Ljava/util/function/BinaryOperator;)V

    .line 98
    .line 99
    .line 100
    move-object v2, v10

    .line 101
    move-object v1, v13

    .line 102
    iput-object v2, v8, Lj$/util/stream/a1;->b:Lj$/util/stream/a1;

    .line 103
    .line 104
    new-instance v6, Lj$/util/stream/a1;

    .line 105
    .line 106
    iget-object v7, v0, Lj$/util/stream/a1;->o:Lj$/util/stream/g1;

    .line 107
    .line 108
    iget-object v10, v0, Lj$/util/stream/a1;->g:Ljava/util/function/Function;

    .line 109
    .line 110
    iget-object v11, v0, Lj$/util/stream/a1;->h:Lj$/util/stream/w0;

    .line 111
    .line 112
    iget-object v12, v0, Lj$/util/stream/a1;->i:Lj$/util/stream/v0;

    .line 113
    .line 114
    iget-object v13, v0, Lj$/util/stream/a1;->j:Ljava/util/function/BiConsumer;

    .line 115
    .line 116
    iget-object v14, v0, Lj$/util/stream/a1;->k:Ljava/util/function/Supplier;

    .line 117
    .line 118
    iget-object v15, v0, Lj$/util/stream/a1;->l:Ljava/util/function/Supplier;

    .line 119
    .line 120
    iget-object v3, v0, Lj$/util/stream/a1;->m:Ljava/util/function/BinaryOperator;

    .line 121
    .line 122
    move-object/from16 v18, v1

    .line 123
    .line 124
    iget-object v1, v0, Lj$/util/stream/a1;->n:Ljava/util/function/BinaryOperator;

    .line 125
    .line 126
    move-object/from16 v17, v1

    .line 127
    .line 128
    move-object/from16 v16, v3

    .line 129
    .line 130
    const/4 v1, 0x1

    .line 131
    invoke-direct/range {v6 .. v17}, Lj$/util/stream/a1;-><init>(Lj$/util/stream/g1;Lj$/util/stream/a1;Lj$/util/Spliterator;Ljava/util/function/Function;Lj$/util/stream/w0;Lj$/util/stream/v0;Ljava/util/function/BiConsumer;Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/BinaryOperator;Ljava/util/function/BinaryOperator;)V

    .line 132
    .line 133
    .line 134
    iput-object v6, v8, Lj$/util/stream/a1;->c:Lj$/util/stream/a1;

    .line 135
    .line 136
    invoke-virtual {v8, v1}, Ljava/util/concurrent/CountedCompleter;->setPendingCount(I)V

    .line 137
    .line 138
    .line 139
    if-eqz v22, :cond_2

    .line 140
    .line 141
    invoke-virtual {v6}, Ljava/util/concurrent/ForkJoinTask;->fork()Ljava/util/concurrent/ForkJoinTask;

    .line 142
    .line 143
    .line 144
    move-object v8, v2

    .line 145
    move-object/from16 v9, v18

    .line 146
    .line 147
    goto :goto_2

    .line 148
    :cond_2
    invoke-virtual {v2}, Ljava/util/concurrent/ForkJoinTask;->fork()Ljava/util/concurrent/ForkJoinTask;

    .line 149
    .line 150
    .line 151
    move-object v8, v6

    .line 152
    :goto_2
    xor-int/lit8 v1, v22, 0x1

    .line 153
    .line 154
    invoke-interface {v9}, Lj$/util/Spliterator;->estimateSize()J

    .line 155
    .line 156
    .line 157
    move-result-wide v2

    .line 158
    goto/16 :goto_0

    .line 159
    .line 160
    :cond_3
    const/4 v1, 0x1

    .line 161
    if-nez v6, :cond_5

    .line 162
    .line 163
    new-instance v9, Lj$/util/stream/b1;

    .line 164
    .line 165
    iget-object v10, v8, Lj$/util/stream/a1;->l:Ljava/util/function/Supplier;

    .line 166
    .line 167
    iget-object v11, v8, Lj$/util/stream/a1;->k:Ljava/util/function/Supplier;

    .line 168
    .line 169
    iget-object v12, v8, Lj$/util/stream/a1;->j:Ljava/util/function/BiConsumer;

    .line 170
    .line 171
    iget-object v13, v8, Lj$/util/stream/a1;->i:Lj$/util/stream/v0;

    .line 172
    .line 173
    iget-object v14, v8, Lj$/util/stream/a1;->h:Lj$/util/stream/w0;

    .line 174
    .line 175
    iget-object v15, v8, Lj$/util/stream/a1;->g:Ljava/util/function/Function;

    .line 176
    .line 177
    invoke-direct/range {v9 .. v15}, Lj$/util/stream/b1;-><init>(Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/util/function/BiConsumer;Lj$/util/stream/v0;Lj$/util/stream/w0;Ljava/util/function/Function;)V

    .line 178
    .line 179
    .line 180
    iput-object v9, v8, Lj$/util/stream/a1;->d:Lj$/util/stream/b1;

    .line 181
    .line 182
    iget-object v0, v8, Lj$/util/stream/a1;->a:Lj$/util/Spliterator;

    .line 183
    .line 184
    invoke-virtual {v9, v0}, Lj$/util/stream/b1;->a(Lj$/util/Spliterator;)V

    .line 185
    .line 186
    .line 187
    iget-boolean v0, v9, Lj$/util/stream/b1;->c:Z

    .line 188
    .line 189
    if-nez v0, :cond_5

    .line 190
    .line 191
    invoke-virtual {v8}, Ljava/util/concurrent/CountedCompleter;->getCompleter()Ljava/util/concurrent/CountedCompleter;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    check-cast v0, Lj$/util/stream/a1;

    .line 196
    .line 197
    move-object v2, v8

    .line 198
    :goto_3
    if-eqz v0, :cond_5

    .line 199
    .line 200
    iget-object v3, v0, Lj$/util/stream/a1;->b:Lj$/util/stream/a1;

    .line 201
    .line 202
    if-ne v3, v2, :cond_4

    .line 203
    .line 204
    iget-object v2, v0, Lj$/util/stream/a1;->c:Lj$/util/stream/a1;

    .line 205
    .line 206
    iput-boolean v1, v2, Lj$/util/stream/a1;->e:Z

    .line 207
    .line 208
    :cond_4
    invoke-virtual {v0}, Ljava/util/concurrent/CountedCompleter;->getCompleter()Ljava/util/concurrent/CountedCompleter;

    .line 209
    .line 210
    .line 211
    move-result-object v2

    .line 212
    check-cast v2, Lj$/util/stream/a1;

    .line 213
    .line 214
    move-object/from16 v23, v2

    .line 215
    .line 216
    move-object v2, v0

    .line 217
    move-object/from16 v0, v23

    .line 218
    .line 219
    goto :goto_3

    .line 220
    :cond_5
    invoke-virtual {v8}, Ljava/util/concurrent/CountedCompleter;->tryComplete()V

    .line 221
    .line 222
    .line 223
    return-void
.end method

.method public final getRawResult()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lj$/util/stream/a1;->d:Lj$/util/stream/b1;

    .line 2
    .line 3
    return-object p0
.end method

.method public final onCompletion(Ljava/util/concurrent/CountedCompleter;)V
    .locals 5

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-object p1, p0, Lj$/util/stream/a1;->a:Lj$/util/Spliterator;

    .line 3
    .line 4
    iget-object v0, p0, Lj$/util/stream/a1;->b:Lj$/util/stream/a1;

    .line 5
    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    iget-object v0, v0, Lj$/util/stream/a1;->d:Lj$/util/stream/b1;

    .line 9
    .line 10
    iget-object v1, p0, Lj$/util/stream/a1;->c:Lj$/util/stream/a1;

    .line 11
    .line 12
    iget-object v1, v1, Lj$/util/stream/a1;->d:Lj$/util/stream/b1;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    iget-boolean v2, v0, Lj$/util/stream/b1;->c:Z

    .line 19
    .line 20
    if-eqz v2, :cond_0

    .line 21
    .line 22
    iget-object v2, p0, Lj$/util/stream/a1;->m:Ljava/util/function/BinaryOperator;

    .line 23
    .line 24
    iget-object v3, v0, Lj$/util/stream/b1;->a:Ljava/lang/Object;

    .line 25
    .line 26
    iget-object v4, v1, Lj$/util/stream/b1;->a:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-interface {v2, v3, v4}, Ljava/util/function/BinaryOperator;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    iput-object v2, v0, Lj$/util/stream/b1;->a:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object v2, p0, Lj$/util/stream/a1;->n:Ljava/util/function/BinaryOperator;

    .line 35
    .line 36
    iget-object v3, v0, Lj$/util/stream/b1;->b:Ljava/lang/Object;

    .line 37
    .line 38
    iget-object v4, v1, Lj$/util/stream/b1;->b:Ljava/lang/Object;

    .line 39
    .line 40
    invoke-interface {v2, v3, v4}, Ljava/util/function/BinaryOperator;->apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    iput-object v2, v0, Lj$/util/stream/b1;->b:Ljava/lang/Object;

    .line 45
    .line 46
    iget-boolean v1, v1, Lj$/util/stream/b1;->c:Z

    .line 47
    .line 48
    iput-boolean v1, v0, Lj$/util/stream/b1;->c:Z

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    if-nez v0, :cond_1

    .line 52
    .line 53
    move-object v0, v1

    .line 54
    :cond_1
    :goto_0
    iput-object v0, p0, Lj$/util/stream/a1;->d:Lj$/util/stream/b1;

    .line 55
    .line 56
    iput-object p1, p0, Lj$/util/stream/a1;->c:Lj$/util/stream/a1;

    .line 57
    .line 58
    iput-object p1, p0, Lj$/util/stream/a1;->b:Lj$/util/stream/a1;

    .line 59
    .line 60
    :cond_2
    return-void
.end method

.method public final setRawResult(Ljava/lang/Object;)V
    .locals 0

    .line 1
    check-cast p1, Lj$/util/stream/b1;

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/IllegalStateException;-><init>()V

    .line 9
    .line 10
    .line 11
    throw p0
.end method
