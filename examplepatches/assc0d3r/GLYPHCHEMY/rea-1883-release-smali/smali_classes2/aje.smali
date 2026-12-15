.class public final Laje;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field private final a:Lajf;

.field private final b:Ljava/lang/Object;

.field private c:Z

.field private d:J

.field private e:J

.field private f:Lajt;

.field private g:J

.field private h:J

.field private final i:Ljava/util/List;

.field private final j:Ljava/util/Map;


# direct methods
.method public constructor <init>(Lajf;)V
    .locals 2

    .line 1
    const-string v0, "outputMatcher"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Laje;->a:Lajf;

    .line 10
    .line 11
    new-instance p1, Ljava/lang/Object;

    .line 12
    .line 13
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Laje;->b:Ljava/lang/Object;

    .line 17
    .line 18
    const-wide/16 v0, 0x1

    .line 19
    .line 20
    iput-wide v0, p0, Laje;->d:J

    .line 21
    .line 22
    const-wide/high16 v0, -0x8000000000000000L

    .line 23
    .line 24
    iput-wide v0, p0, Laje;->e:J

    .line 25
    .line 26
    iput-wide v0, p0, Laje;->g:J

    .line 27
    .line 28
    iput-wide v0, p0, Laje;->h:J

    .line 29
    .line 30
    new-instance p1, Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 33
    .line 34
    .line 35
    iput-object p1, p0, Laje;->i:Ljava/util/List;

    .line 36
    .line 37
    new-instance p1, Ljava/util/LinkedHashMap;

    .line 38
    .line 39
    invoke-direct {p1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 40
    .line 41
    .line 42
    iput-object p1, p0, Laje;->j:Ljava/util/Map;

    .line 43
    .line 44
    return-void
.end method

.method private final d(ZJJ)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Laje;->i:Ljava/util/List;

    .line 7
    .line 8
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_1

    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    move-object v3, v2

    .line 23
    check-cast v3, Lajd;

    .line 24
    .line 25
    iget-boolean v4, v3, Lajd;->a:Z

    .line 26
    .line 27
    if-ne v4, p1, :cond_0

    .line 28
    .line 29
    iget-wide v4, v3, Lajd;->c:J

    .line 30
    .line 31
    cmp-long v4, v4, p2

    .line 32
    .line 33
    if-gez v4, :cond_0

    .line 34
    .line 35
    iget-wide v3, v3, Lajd;->d:J

    .line 36
    .line 37
    cmp-long v3, v3, p4

    .line 38
    .line 39
    if-gez v3, :cond_0

    .line 40
    .line 41
    invoke-interface {v0, v2}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    :cond_0
    goto :goto_0

    .line 45
    :cond_1
    invoke-interface {p0, v0}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 46
    .line 47
    .line 48
    return-object v0
.end method


# virtual methods
.method public final a(J)V
    .locals 9

    .line 1
    iget-object v0, p0, Laje;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Laje;->c:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    monitor-exit v0

    .line 9
    goto :goto_1

    .line 10
    :cond_0
    :try_start_1
    iput-wide p1, p0, Laje;->g:J

    .line 11
    .line 12
    iget-object v1, p0, Laje;->i:Ljava/util/List;

    .line 13
    .line 14
    invoke-interface {v1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    const/4 v3, 0x0

    .line 19
    const/4 v4, 0x0

    .line 20
    move-object v5, v3

    .line 21
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v6

    .line 25
    if-eqz v6, :cond_2

    .line 26
    .line 27
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v6

    .line 31
    move-object v7, v6

    .line 32
    check-cast v7, Lajd;

    .line 33
    .line 34
    iget-wide v7, v7, Lajd;->b:J

    .line 35
    .line 36
    invoke-static {v7, v8, p1, p2}, La;->q(JJ)Z

    .line 37
    .line 38
    .line 39
    move-result v7

    .line 40
    if-eqz v7, :cond_1

    .line 41
    .line 42
    if-nez v4, :cond_3

    .line 43
    .line 44
    const/4 v4, 0x1

    .line 45
    move-object v5, v6

    .line 46
    :cond_1
    goto :goto_0

    .line 47
    :cond_2
    if-nez v4, :cond_4

    .line 48
    .line 49
    :cond_3
    move-object v5, v3

    .line 50
    :cond_4
    check-cast v5, Lajd;

    .line 51
    .line 52
    if-eqz v5, :cond_5

    .line 53
    .line 54
    iget-wide p1, v5, Lajd;->d:J

    .line 55
    .line 56
    iput-wide p1, p0, Laje;->h:J

    .line 57
    .line 58
    invoke-interface {v1, v5}, Ljava/util/List;->remove(Ljava/lang/Object;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 59
    .line 60
    .line 61
    move-object v3, v5

    .line 62
    :cond_5
    monitor-exit v0

    .line 63
    if-eqz v3, :cond_6

    .line 64
    .line 65
    const/16 p0, 0xa

    .line 66
    .line 67
    invoke-virtual {v3, p0}, Lajd;->b(I)V

    .line 68
    .line 69
    .line 70
    :cond_6
    :goto_1
    return-void

    .line 71
    :catchall_0
    move-exception p0

    .line 72
    monitor-exit v0

    .line 73
    throw p0
.end method

.method public final b(JLjava/lang/Object;)V
    .locals 14

    .line 1
    move-wide v6, p1

    .line 2
    move-object/from16 v8, p3

    .line 3
    .line 4
    iget-object v9, p0, Laje;->b:Ljava/lang/Object;

    .line 5
    .line 6
    monitor-enter v9

    .line 7
    :try_start_0
    iget-boolean v1, p0, Laje;->c:Z

    .line 8
    .line 9
    const/4 v10, 0x0

    .line 10
    if-nez v1, :cond_4

    .line 11
    .line 12
    iget-object v1, p0, Laje;->a:Lajf;

    .line 13
    .line 14
    iget-wide v2, p0, Laje;->h:J

    .line 15
    .line 16
    invoke-virtual {v1, v2, v3, v6, v7}, Lajf;->a(JJ)Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-nez v2, :cond_4

    .line 21
    .line 22
    iget-object v11, p0, Laje;->i:Ljava/util/List;

    .line 23
    .line 24
    invoke-interface {v11}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    if-eqz v3, :cond_0

    .line 33
    .line 34
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    move-object v4, v3

    .line 39
    check-cast v4, Lajd;

    .line 40
    .line 41
    iget-wide v4, v4, Lajd;->d:J

    .line 42
    .line 43
    invoke-virtual {v1, v4, v5, v6, v7}, Lajf;->a(JJ)Z

    .line 44
    .line 45
    .line 46
    move-result v4

    .line 47
    if-nez v4, :cond_1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    move-object v3, v10

    .line 51
    :cond_1
    move-object v12, v3

    .line 52
    check-cast v12, Lajd;

    .line 53
    .line 54
    if-eqz v12, :cond_2

    .line 55
    .line 56
    iget-boolean v1, v12, Lajd;->a:Z

    .line 57
    .line 58
    iget-wide v2, v12, Lajd;->c:J

    .line 59
    .line 60
    iget-wide v4, v12, Lajd;->d:J

    .line 61
    .line 62
    move-object v0, p0

    .line 63
    invoke-direct/range {v0 .. v5}, Laje;->d(ZJJ)Ljava/util/List;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    invoke-virtual {v12, v6, v7, v8}, Lajd;->a(JLjava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    invoke-interface {v11, v12}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    goto :goto_2

    .line 74
    :cond_2
    iget-object v0, p0, Laje;->j:Ljava/util/Map;

    .line 75
    .line 76
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 77
    .line 78
    .line 79
    move-result-object v1

    .line 80
    new-instance v2, Lajg;

    .line 81
    .line 82
    invoke-direct {v2, v8}, Lajg;-><init>(Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    invoke-interface {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    invoke-interface {v0}, Ljava/util/Map;->size()I

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    const/4 v2, 0x3

    .line 93
    if-le v1, v2, :cond_3

    .line 94
    .line 95
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    invoke-static {v1}, Lzws;->aL(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v1

    .line 103
    check-cast v1, Ljava/lang/Number;

    .line 104
    .line 105
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 106
    .line 107
    .line 108
    move-result-wide v1

    .line 109
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    invoke-interface {v0, v1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    goto :goto_1

    .line 118
    :cond_3
    move-object v0, v10

    .line 119
    goto :goto_2

    .line 120
    :cond_4
    new-instance v0, Lajg;

    .line 121
    .line 122
    invoke-direct {v0, v8}, Lajg;-><init>(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 123
    .line 124
    .line 125
    :goto_1
    move-object v13, v10

    .line 126
    move-object v10, v0

    .line 127
    move-object v0, v13

    .line 128
    :goto_2
    monitor-exit v9

    .line 129
    check-cast v10, Lajg;

    .line 130
    .line 131
    if-eqz v0, :cond_5

    .line 132
    .line 133
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 138
    .line 139
    .line 140
    move-result v1

    .line 141
    if-eqz v1, :cond_5

    .line 142
    .line 143
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v1

    .line 147
    check-cast v1, Lajd;

    .line 148
    .line 149
    const/16 v2, 0xc

    .line 150
    .line 151
    invoke-virtual {v1, v2}, Lajd;->b(I)V

    .line 152
    .line 153
    .line 154
    goto :goto_3

    .line 155
    :cond_5
    return-void

    .line 156
    :catchall_0
    move-exception v0

    .line 157
    monitor-exit v9

    .line 158
    throw v0
.end method

.method public final c(JJJLajc;)V
    .locals 22

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-wide/from16 v2, p1

    .line 4
    .line 5
    move-wide/from16 v8, p5

    .line 6
    .line 7
    move-object/from16 v10, p7

    .line 8
    .line 9
    const-string v1, "outputListener"

    .line 10
    .line 11
    invoke-static {v10, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    new-instance v11, Lacyx;

    .line 15
    .line 16
    invoke-direct {v11}, Ljava/lang/Object;-><init>()V

    .line 17
    .line 18
    .line 19
    iget-object v12, v0, Laje;->b:Ljava/lang/Object;

    .line 20
    .line 21
    monitor-enter v12

    .line 22
    :try_start_0
    iget-object v13, v0, Laje;->i:Ljava/util/List;

    .line 23
    .line 24
    invoke-interface {v13}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    if-eqz v4, :cond_0

    .line 33
    .line 34
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    move-object v5, v4

    .line 39
    check-cast v5, Lajd;

    .line 40
    .line 41
    iget-wide v5, v5, Lajd;->b:J

    .line 42
    .line 43
    invoke-static {v5, v6, v2, v3}, La;->q(JJ)Z

    .line 44
    .line 45
    .line 46
    move-result v5

    .line 47
    if-nez v5, :cond_1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const/4 v4, 0x0

    .line 51
    :cond_1
    check-cast v4, Lajd;

    .line 52
    .line 53
    if-eqz v4, :cond_2

    .line 54
    .line 55
    const-string v0, "CXCP"

    .line 56
    .line 57
    invoke-static {v2, v3}, Lajt;->a(J)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    invoke-static/range {p3 .. p4}, Lzx;->a(J)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v2

    .line 65
    new-instance v3, Ljava/lang/StringBuilder;

    .line 66
    .line 67
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 68
    .line 69
    .line 70
    const-string v5, "onOutputStarted was invoked multiple times with a previously started output!onOutputStarted with "

    .line 71
    .line 72
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 73
    .line 74
    .line 75
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    const-string v1, ", "

    .line 79
    .line 80
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    const-string v1, ", "

    .line 87
    .line 88
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 89
    .line 90
    .line 91
    invoke-virtual {v3, v8, v9}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    const-string v1, ". Previously started output: "

    .line 95
    .line 96
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    const-string v1, ". Ignoring."

    .line 103
    .line 104
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v1

    .line 111
    invoke-static {v0, v1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 112
    .line 113
    .line 114
    monitor-exit v12

    .line 115
    return-void

    .line 116
    :cond_2
    :try_start_1
    iget-boolean v15, v0, Laje;->c:Z

    .line 117
    .line 118
    iget-wide v6, v0, Laje;->d:J

    .line 119
    .line 120
    const-wide/16 v4, 0x1

    .line 121
    .line 122
    add-long/2addr v4, v6

    .line 123
    iput-wide v4, v0, Laje;->d:J

    .line 124
    .line 125
    const/16 v16, 0x1

    .line 126
    .line 127
    if-nez v15, :cond_a

    .line 128
    .line 129
    iget-wide v4, v0, Laje;->g:J

    .line 130
    .line 131
    cmp-long v1, v4, v2

    .line 132
    .line 133
    if-eqz v1, :cond_a

    .line 134
    .line 135
    iget-wide v4, v0, Laje;->h:J

    .line 136
    .line 137
    cmp-long v1, v4, v8

    .line 138
    .line 139
    if-eqz v1, :cond_a

    .line 140
    .line 141
    iget-object v1, v0, Laje;->f:Lajt;

    .line 142
    .line 143
    const/16 v17, 0x0

    .line 144
    .line 145
    if-eqz v1, :cond_3

    .line 146
    .line 147
    iget-wide v4, v1, Lajt;->a:J

    .line 148
    .line 149
    cmp-long v1, v2, v4

    .line 150
    .line 151
    if-gez v1, :cond_3

    .line 152
    .line 153
    move/from16 v1, v16

    .line 154
    .line 155
    goto :goto_1

    .line 156
    :cond_3
    move/from16 v1, v17

    .line 157
    .line 158
    :goto_1
    if-nez v1, :cond_4

    .line 159
    .line 160
    new-instance v4, Lajt;

    .line 161
    .line 162
    invoke-direct {v4, v2, v3}, Lajt;-><init>(J)V

    .line 163
    .line 164
    .line 165
    iput-object v4, v0, Laje;->f:Lajt;

    .line 166
    .line 167
    :cond_4
    iget-wide v4, v0, Laje;->e:J

    .line 168
    .line 169
    cmp-long v4, v8, v4

    .line 170
    .line 171
    if-ltz v4, :cond_5

    .line 172
    .line 173
    iput-wide v8, v0, Laje;->e:J

    .line 174
    .line 175
    :cond_5
    if-nez v1, :cond_6

    .line 176
    .line 177
    if-ltz v4, :cond_6

    .line 178
    .line 179
    move/from16 v1, v17

    .line 180
    .line 181
    goto :goto_2

    .line 182
    :cond_6
    move/from16 v1, v16

    .line 183
    .line 184
    :goto_2
    iget-object v4, v0, Laje;->j:Ljava/util/Map;

    .line 185
    .line 186
    invoke-interface {v4}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 187
    .line 188
    .line 189
    move-result-object v5

    .line 190
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 191
    .line 192
    .line 193
    move-result-object v5

    .line 194
    :goto_3
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 195
    .line 196
    .line 197
    move-result v18

    .line 198
    if-eqz v18, :cond_7

    .line 199
    .line 200
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object v18

    .line 204
    move-object/from16 v19, v18

    .line 205
    .line 206
    check-cast v19, Ljava/lang/Number;

    .line 207
    .line 208
    move/from16 v21, v15

    .line 209
    .line 210
    invoke-virtual/range {v19 .. v19}, Ljava/lang/Number;->longValue()J

    .line 211
    .line 212
    .line 213
    move-result-wide v14

    .line 214
    move/from16 v19, v1

    .line 215
    .line 216
    iget-object v1, v0, Laje;->a:Lajf;

    .line 217
    .line 218
    invoke-virtual {v1, v8, v9, v14, v15}, Lajf;->a(JJ)Z

    .line 219
    .line 220
    .line 221
    move-result v1

    .line 222
    if-nez v1, :cond_8

    .line 223
    .line 224
    move/from16 v1, v19

    .line 225
    .line 226
    move/from16 v15, v21

    .line 227
    .line 228
    goto :goto_3

    .line 229
    :cond_7
    move/from16 v19, v1

    .line 230
    .line 231
    move/from16 v21, v15

    .line 232
    .line 233
    const/16 v18, 0x0

    .line 234
    .line 235
    :cond_8
    move-object/from16 v14, v18

    .line 236
    .line 237
    check-cast v14, Ljava/lang/Long;

    .line 238
    .line 239
    if-eqz v14, :cond_9

    .line 240
    .line 241
    invoke-interface {v4, v14}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 242
    .line 243
    .line 244
    move-result-object v13

    .line 245
    move-wide v2, v6

    .line 246
    move-wide v4, v8

    .line 247
    move/from16 v1, v19

    .line 248
    .line 249
    invoke-direct/range {v0 .. v5}, Laje;->d(ZJJ)Ljava/util/List;

    .line 250
    .line 251
    .line 252
    move-result-object v0

    .line 253
    move-object/from16 v20, v13

    .line 254
    .line 255
    move-object v3, v14

    .line 256
    move-object v14, v0

    .line 257
    goto :goto_7

    .line 258
    :cond_9
    move/from16 v1, v19

    .line 259
    .line 260
    new-instance v0, Lajd;

    .line 261
    .line 262
    move-wide/from16 v4, p3

    .line 263
    .line 264
    move-wide/from16 v8, p5

    .line 265
    .line 266
    invoke-direct/range {v0 .. v10}, Lajd;-><init>(ZJJJJLajc;)V

    .line 267
    .line 268
    .line 269
    invoke-interface {v13, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 270
    .line 271
    .line 272
    move/from16 v16, v17

    .line 273
    .line 274
    const/4 v3, 0x0

    .line 275
    goto :goto_6

    .line 276
    :cond_a
    move/from16 v21, v15

    .line 277
    .line 278
    iget-object v1, v0, Laje;->j:Ljava/util/Map;

    .line 279
    .line 280
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 281
    .line 282
    .line 283
    move-result-object v2

    .line 284
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 285
    .line 286
    .line 287
    move-result-object v2

    .line 288
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 289
    .line 290
    .line 291
    move-result v3

    .line 292
    if-eqz v3, :cond_b

    .line 293
    .line 294
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 295
    .line 296
    .line 297
    move-result-object v3

    .line 298
    move-object v4, v3

    .line 299
    check-cast v4, Ljava/lang/Number;

    .line 300
    .line 301
    invoke-virtual {v4}, Ljava/lang/Number;->longValue()J

    .line 302
    .line 303
    .line 304
    move-result-wide v4

    .line 305
    iget-object v6, v0, Laje;->a:Lajf;

    .line 306
    .line 307
    invoke-virtual {v6, v8, v9, v4, v5}, Lajf;->a(JJ)Z

    .line 308
    .line 309
    .line 310
    move-result v4

    .line 311
    if-nez v4, :cond_c

    .line 312
    .line 313
    goto :goto_4

    .line 314
    :cond_b
    const/4 v3, 0x0

    .line 315
    :cond_c
    check-cast v3, Ljava/lang/Long;

    .line 316
    .line 317
    if-eqz v3, :cond_d

    .line 318
    .line 319
    invoke-virtual {v3}, Ljava/lang/Number;->longValue()J

    .line 320
    .line 321
    .line 322
    invoke-interface {v1, v3}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 323
    .line 324
    .line 325
    move-result-object v0

    .line 326
    check-cast v0, Lajg;

    .line 327
    .line 328
    goto :goto_5

    .line 329
    :cond_d
    const/4 v0, 0x0

    .line 330
    :goto_5
    iput-object v0, v11, Lacyx;->a:Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 331
    .line 332
    :goto_6
    const/4 v14, 0x0

    .line 333
    const/16 v20, 0x0

    .line 334
    .line 335
    :goto_7
    monitor-exit v12

    .line 336
    if-eqz v14, :cond_e

    .line 337
    .line 338
    invoke-interface {v14}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 339
    .line 340
    .line 341
    move-result-object v0

    .line 342
    :goto_8
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 343
    .line 344
    .line 345
    move-result v1

    .line 346
    if-eqz v1, :cond_e

    .line 347
    .line 348
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 349
    .line 350
    .line 351
    move-result-object v1

    .line 352
    check-cast v1, Lajd;

    .line 353
    .line 354
    const/16 v2, 0xc

    .line 355
    .line 356
    invoke-virtual {v1, v2}, Lajd;->b(I)V

    .line 357
    .line 358
    .line 359
    goto :goto_8

    .line 360
    :cond_e
    iget-object v0, v11, Lacyx;->a:Ljava/lang/Object;

    .line 361
    .line 362
    check-cast v0, Lajg;

    .line 363
    .line 364
    if-eqz v16, :cond_12

    .line 365
    .line 366
    if-eqz v21, :cond_f

    .line 367
    .line 368
    new-instance v0, Laaq;

    .line 369
    .line 370
    const/16 v1, 0xb

    .line 371
    .line 372
    invoke-direct {v0, v1}, Laaq;-><init>(I)V

    .line 373
    .line 374
    .line 375
    goto :goto_9

    .line 376
    :cond_f
    move-object/from16 v0, v20

    .line 377
    .line 378
    check-cast v0, Lajg;

    .line 379
    .line 380
    if-eqz v0, :cond_10

    .line 381
    .line 382
    iget-object v0, v0, Lajg;->a:Ljava/lang/Object;

    .line 383
    .line 384
    goto :goto_9

    .line 385
    :cond_10
    new-instance v0, Laaq;

    .line 386
    .line 387
    const/16 v1, 0xa

    .line 388
    .line 389
    invoke-direct {v0, v1}, Laaq;-><init>(I)V

    .line 390
    .line 391
    .line 392
    :goto_9
    if-eqz v3, :cond_11

    .line 393
    .line 394
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 395
    .line 396
    .line 397
    :cond_11
    invoke-interface {v10, v0}, Lajc;->b(Ljava/lang/Object;)V

    .line 398
    .line 399
    .line 400
    :cond_12
    return-void

    .line 401
    :catchall_0
    move-exception v0

    .line 402
    monitor-exit v12

    .line 403
    throw v0
.end method

.method public final close()V
    .locals 3

    .line 1
    iget-object v0, p0, Laje;->b:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Laje;->c:Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    monitor-exit v0

    .line 9
    goto :goto_2

    .line 10
    :cond_0
    const/4 v1, 0x1

    .line 11
    :try_start_1
    iput-boolean v1, p0, Laje;->c:Z

    .line 12
    .line 13
    iget-object v1, p0, Laje;->j:Ljava/util/Map;

    .line 14
    .line 15
    invoke-interface {v1}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    invoke-static {v2}, Lzws;->bf(Ljava/util/Collection;)Ljava/util/List;

    .line 20
    .line 21
    .line 22
    move-result-object v2

    .line 23
    invoke-interface {v1}, Ljava/util/Map;->clear()V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Laje;->i:Ljava/util/List;

    .line 27
    .line 28
    invoke-static {p0}, Lzws;->bf(Ljava/util/Collection;)Ljava/util/List;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    invoke-interface {p0}, Ljava/util/List;->clear()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 33
    .line 34
    .line 35
    monitor-exit v0

    .line 36
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-eqz v0, :cond_1

    .line 45
    .line 46
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Lajg;

    .line 51
    .line 52
    iget-object v0, v0, Lajg;->a:Ljava/lang/Object;

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    if-eqz v0, :cond_2

    .line 64
    .line 65
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Lajd;

    .line 70
    .line 71
    const/16 v1, 0xb

    .line 72
    .line 73
    invoke-virtual {v0, v1}, Lajd;->b(I)V

    .line 74
    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_2
    :goto_2
    return-void

    .line 78
    :catchall_0
    move-exception p0

    .line 79
    monitor-exit v0

    .line 80
    throw p0
.end method
