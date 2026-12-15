.class public final Lgcu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# static fields
.field private static final b:Lxhg;


# instance fields
.field public volatile a:Z

.field private final c:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

.field private final d:Lqhw;

.field private final e:Lqzm;

.field private final f:Ljava/util/List;

.field private final g:I

.field private final h:Lgea;

.field private final i:J

.field private final j:Lgeh;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/delight5/MainLanguageModelLoader"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgcu;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;Lgeh;Lqhw;Ljava/util/List;I)V
    .locals 1

    .line 1
    const-string v0, "lm_tracker"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {p1}, Lgea;->a(Landroid/content/Context;)Lgea;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Lgcu;->c:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 15
    .line 16
    iput-object p4, p0, Lgcu;->d:Lqhw;

    .line 17
    .line 18
    iput-object p3, p0, Lgcu;->j:Lgeh;

    .line 19
    .line 20
    iput-object v0, p0, Lgcu;->e:Lqzm;

    .line 21
    .line 22
    iput-object p5, p0, Lgcu;->f:Ljava/util/List;

    .line 23
    .line 24
    iput p6, p0, Lgcu;->g:I

    .line 25
    .line 26
    iput-object p1, p0, Lgcu;->h:Lgea;

    .line 27
    .line 28
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 29
    .line 30
    .line 31
    move-result-wide p1

    .line 32
    iput-wide p1, p0, Lgcu;->i:J

    .line 33
    .line 34
    const/4 p1, 0x0

    .line 35
    iput-boolean p1, p0, Lgcu;->a:Z

    .line 36
    .line 37
    sget-object p0, Lgbi;->R:Lgbi;

    .line 38
    .line 39
    invoke-static {p6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    const/4 p3, 0x1

    .line 44
    new-array p3, p3, [Ljava/lang/Object;

    .line 45
    .line 46
    aput-object p2, p3, p1

    .line 47
    .line 48
    invoke-interface {p4, p0, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    return-void
.end method

.method static b(Ljava/util/Locale;)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-string v0, "lm_available_"

    .line 16
    .line 17
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method static c(Ljava/util/Locale;)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-string v0, "lm_change_"

    .line 16
    .line 17
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method private final d(Ljava/util/Locale;)I
    .locals 1

    .line 1
    iget-object p0, p0, Lgcu;->e:Lqzm;

    .line 2
    .line 3
    invoke-static {p1}, Lgcu;->b(Ljava/util/Locale;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-virtual {p0, p1, v0}, Lcgm;->b(Ljava/lang/String;I)I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method private static e(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_1

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const-string p0, "UNKNOWN"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const-string p0, "NOT_AVAILABLE"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_1
    const-string p0, "AVAILABLE"

    .line 14
    .line 15
    :goto_0
    return-object p0
.end method

.method private final f(Ljava/util/Locale;I)V
    .locals 9

    .line 1
    invoke-direct {p0, p1}, Lgcu;->d(Ljava/util/Locale;)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sget-object v1, Lgcu;->b:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Lxhd;

    .line 12
    .line 13
    const/16 v3, 0x149

    .line 14
    .line 15
    const-string v4, "com/google/android/apps/inputmethod/libs/delight5/MainLanguageModelLoader"

    .line 16
    .line 17
    const-string v5, "updateLmAvailableState"

    .line 18
    .line 19
    const-string v6, "MainLanguageModelLoader.java"

    .line 20
    .line 21
    invoke-interface {v2, v4, v5, v3, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Lxhd;

    .line 26
    .line 27
    invoke-static {v0}, Lgcu;->e(I)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    const-string v7, "updateLmAvailableState(): locale? %s prevState? %s"

    .line 32
    .line 33
    invoke-interface {v2, v7, p1, v3}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    const/4 v2, 0x2

    .line 37
    if-nez v0, :cond_1

    .line 38
    .line 39
    if-ne p2, v2, :cond_0

    .line 40
    .line 41
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 46
    .line 47
    .line 48
    move-result-wide v2

    .line 49
    iget-object v0, p0, Lgcu;->e:Lqzm;

    .line 50
    .line 51
    invoke-static {p1}, Lgcu;->c(Ljava/util/Locale;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v7

    .line 55
    invoke-virtual {v0, v7, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 56
    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_0
    const/4 v0, 0x0

    .line 60
    :cond_1
    const/4 v3, 0x1

    .line 61
    if-ne v0, v2, :cond_3

    .line 62
    .line 63
    if-ne p2, v3, :cond_2

    .line 64
    .line 65
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 70
    .line 71
    .line 72
    move-result-wide v2

    .line 73
    iget-object v0, p0, Lgcu;->e:Lqzm;

    .line 74
    .line 75
    invoke-static {p1}, Lgcu;->c(Ljava/util/Locale;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v7

    .line 79
    invoke-virtual {v0, v7, v2, v3}, Lcgm;->h(Ljava/lang/String;J)V

    .line 80
    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_2
    move v0, v2

    .line 84
    goto :goto_0

    .line 85
    :cond_3
    move v2, v0

    .line 86
    move v0, p2

    .line 87
    :goto_0
    if-nez v2, :cond_4

    .line 88
    .line 89
    if-ne p2, v3, :cond_4

    .line 90
    .line 91
    iget-object p2, p0, Lgcu;->e:Lqzm;

    .line 92
    .line 93
    invoke-static {p1}, Lgcu;->c(Ljava/util/Locale;)Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v2

    .line 97
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 98
    .line 99
    .line 100
    move-result-object v3

    .line 101
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 102
    .line 103
    .line 104
    move-result-wide v7

    .line 105
    invoke-virtual {p2, v2, v7, v8}, Lcgm;->h(Ljava/lang/String;J)V

    .line 106
    .line 107
    .line 108
    :cond_4
    move p2, v0

    .line 109
    :goto_1
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object v0

    .line 113
    check-cast v0, Lxhd;

    .line 114
    .line 115
    const/16 v1, 0x15d

    .line 116
    .line 117
    invoke-interface {v0, v4, v5, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    check-cast v0, Lxhd;

    .line 122
    .line 123
    invoke-static {p2}, Lgcu;->e(I)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v1

    .line 127
    const-string v2, "updateLmAvailableState(): locale? %s newState? %s"

    .line 128
    .line 129
    invoke-interface {v0, v2, p1, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 130
    .line 131
    .line 132
    iget-object p0, p0, Lgcu;->e:Lqzm;

    .line 133
    .line 134
    invoke-static {p1}, Lgcu;->b(Ljava/util/Locale;)Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    invoke-virtual {p0, p1, p2}, Lcgm;->g(Ljava/lang/String;I)V

    .line 139
    .line 140
    .line 141
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 24

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    const-string v2, "com/google/android/apps/inputmethod/libs/delight5/MainLanguageModelLoader"

    .line 4
    .line 5
    const-string v3, "MainLanguageModelLoader.java"

    .line 6
    .line 7
    const/4 v4, 0x1

    .line 8
    :try_start_0
    sget-object v0, Lgcu;->b:Lxhg;

    .line 9
    .line 10
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    check-cast v0, Lxhd;

    .line 15
    .line 16
    const-string v5, "loadInternal"

    .line 17
    .line 18
    const/16 v6, 0x96

    .line 19
    .line 20
    invoke-interface {v0, v2, v5, v6, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lxhd;

    .line 25
    .line 26
    const-string v5, "Running LM loader for %s"

    .line 27
    .line 28
    iget-object v6, v1, Lgcu;->f:Ljava/util/List;

    .line 29
    .line 30
    invoke-interface {v0, v5, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 34
    .line 35
    .line 36
    move-result-wide v7

    .line 37
    iget-object v0, v1, Lgcu;->d:Lqhw;

    .line 38
    .line 39
    iget v5, v1, Lgcu;->g:I

    .line 40
    .line 41
    const/4 v9, 0x3

    .line 42
    const/4 v10, 0x2

    .line 43
    if-eq v5, v4, :cond_2

    .line 44
    .line 45
    if-eq v5, v10, :cond_1

    .line 46
    .line 47
    if-eq v5, v9, :cond_0

    .line 48
    .line 49
    sget-object v11, Lgbl;->Z:Lgbl;

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_0
    sget-object v11, Lgbl;->Y:Lgbl;

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_1
    sget-object v11, Lgbl;->X:Lgbl;

    .line 56
    .line 57
    goto :goto_0

    .line 58
    :cond_2
    sget-object v11, Lgbl;->W:Lgbl;

    .line 59
    .line 60
    :goto_0
    iget-wide v12, v1, Lgcu;->i:J

    .line 61
    .line 62
    sub-long/2addr v7, v12

    .line 63
    invoke-interface {v0, v11, v7, v8}, Lqhw;->p(Lqif;J)V

    .line 64
    .line 65
    .line 66
    new-instance v7, Ljava/util/HashMap;

    .line 67
    .line 68
    invoke-direct {v7}, Ljava/util/HashMap;-><init>()V

    .line 69
    .line 70
    .line 71
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 72
    .line 73
    .line 74
    move-result-object v8

    .line 75
    :goto_1
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 76
    .line 77
    .line 78
    move-result v11

    .line 79
    const/4 v12, 0x0

    .line 80
    if-eqz v11, :cond_4

    .line 81
    .line 82
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v11

    .line 86
    check-cast v11, Ljava/util/Locale;

    .line 87
    .line 88
    invoke-direct {v1, v11}, Lgcu;->d(Ljava/util/Locale;)I

    .line 89
    .line 90
    .line 91
    move-result v13

    .line 92
    if-ne v13, v4, :cond_3

    .line 93
    .line 94
    move v12, v4

    .line 95
    :cond_3
    invoke-static {v12}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 96
    .line 97
    .line 98
    move-result-object v12

    .line 99
    invoke-interface {v7, v11, v12}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_4
    iget-object v8, v1, Lgcu;->j:Lgeh;

    .line 104
    .line 105
    invoke-virtual {v8, v6, v4}, Lgeh;->a(Ljava/util/List;Z)Ljava/util/List;

    .line 106
    .line 107
    .line 108
    move-result-object v11

    .line 109
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 110
    .line 111
    .line 112
    new-instance v13, Ljava/util/ArrayList;

    .line 113
    .line 114
    invoke-direct {v13}, Ljava/util/ArrayList;-><init>()V

    .line 115
    .line 116
    .line 117
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 118
    .line 119
    .line 120
    move-result-object v14

    .line 121
    :goto_2
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 122
    .line 123
    .line 124
    move-result v15

    .line 125
    if-eqz v15, :cond_6

    .line 126
    .line 127
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v15

    .line 131
    check-cast v15, Ljcv;

    .line 132
    .line 133
    move/from16 v16, v9

    .line 134
    .line 135
    iget-object v9, v1, Lgcu;->h:Lgea;

    .line 136
    .line 137
    iget-object v15, v15, Ljcv;->b:Ljava/lang/Object;

    .line 138
    .line 139
    move-object v10, v15

    .line 140
    check-cast v10, Ljava/util/Locale;

    .line 141
    .line 142
    invoke-virtual {v9, v10}, Lgea;->b(Ljava/util/Locale;)Ljava/util/Locale;

    .line 143
    .line 144
    .line 145
    move-result-object v9

    .line 146
    if-eqz v9, :cond_5

    .line 147
    .line 148
    invoke-interface {v13, v15}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 149
    .line 150
    .line 151
    :cond_5
    move/from16 v9, v16

    .line 152
    .line 153
    goto :goto_2

    .line 154
    :cond_6
    move/from16 v16, v9

    .line 155
    .line 156
    invoke-interface {v13}, Ljava/util/List;->isEmpty()Z

    .line 157
    .line 158
    .line 159
    move-result v9

    .line 160
    if-nez v9, :cond_7

    .line 161
    .line 162
    invoke-virtual {v8, v13, v12}, Lgeh;->a(Ljava/util/List;Z)Ljava/util/List;

    .line 163
    .line 164
    .line 165
    :cond_7
    new-instance v9, Ljava/util/ArrayList;

    .line 166
    .line 167
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 168
    .line 169
    .line 170
    new-instance v10, Ljava/util/ArrayList;

    .line 171
    .line 172
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 173
    .line 174
    .line 175
    invoke-interface {v11}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 176
    .line 177
    .line 178
    move-result-object v11

    .line 179
    :goto_3
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 180
    .line 181
    .line 182
    move-result v14

    .line 183
    if-eqz v14, :cond_9

    .line 184
    .line 185
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object v14

    .line 189
    check-cast v14, Ljcv;

    .line 190
    .line 191
    iget-object v15, v14, Ljcv;->b:Ljava/lang/Object;

    .line 192
    .line 193
    invoke-interface {v13, v15}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 194
    .line 195
    .line 196
    move-result v18

    .line 197
    if-eqz v18, :cond_8

    .line 198
    .line 199
    invoke-interface {v10, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 200
    .line 201
    .line 202
    invoke-interface {v9, v15}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    goto :goto_4

    .line 206
    :cond_8
    invoke-interface {v10, v14}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 207
    .line 208
    .line 209
    :goto_4
    goto :goto_3

    .line 210
    :cond_9
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 211
    .line 212
    .line 213
    move-result v11

    .line 214
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 215
    .line 216
    .line 217
    move-result v13

    .line 218
    if-ge v11, v13, :cond_a

    .line 219
    .line 220
    move v11, v4

    .line 221
    goto :goto_5

    .line 222
    :cond_a
    move v11, v12

    .line 223
    :goto_5
    new-instance v13, Ljava/util/ArrayList;

    .line 224
    .line 225
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 226
    .line 227
    .line 228
    move-result v14

    .line 229
    invoke-direct {v13, v14}, Ljava/util/ArrayList;-><init>(I)V

    .line 230
    .line 231
    .line 232
    new-instance v14, Lwza;

    .line 233
    .line 234
    const/4 v15, 0x4

    .line 235
    invoke-direct {v14, v15}, Lwza;-><init>(I)V

    .line 236
    .line 237
    .line 238
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 239
    .line 240
    .line 241
    move-result-object v18

    .line 242
    :goto_6
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->hasNext()Z

    .line 243
    .line 244
    .line 245
    move-result v19

    .line 246
    if-eqz v19, :cond_e

    .line 247
    .line 248
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 249
    .line 250
    .line 251
    move-result-object v19

    .line 252
    move/from16 v20, v15

    .line 253
    .line 254
    move-object/from16 v15, v19

    .line 255
    .line 256
    check-cast v15, Ljcv;

    .line 257
    .line 258
    move/from16 v19, v12

    .line 259
    .line 260
    iget-object v12, v15, Ljcv;->a:Ljava/lang/Object;

    .line 261
    .line 262
    if-eqz v12, :cond_b

    .line 263
    .line 264
    iget-object v15, v15, Ljcv;->b:Ljava/lang/Object;

    .line 265
    .line 266
    move-object/from16 v21, v15

    .line 267
    .line 268
    check-cast v21, Ljava/util/Locale;

    .line 269
    .line 270
    invoke-static/range {v21 .. v21}, Lskw;->e(Ljava/util/Locale;)Lskw;

    .line 271
    .line 272
    .line 273
    move-result-object v4

    .line 274
    move/from16 v21, v5

    .line 275
    .line 276
    move-object v5, v12

    .line 277
    check-cast v5, Lzin;

    .line 278
    .line 279
    move-object/from16 v23, v6

    .line 280
    .line 281
    iget-wide v5, v5, Lzin;->l:J

    .line 282
    .line 283
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 284
    .line 285
    .line 286
    move-result-object v5

    .line 287
    invoke-virtual {v14, v4, v5}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 288
    .line 289
    .line 290
    iget-object v4, v1, Lgcu;->c:Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;

    .line 291
    .line 292
    iget-object v5, v4, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->k:Lgba;

    .line 293
    .line 294
    move-object v6, v12

    .line 295
    check-cast v6, Lzin;

    .line 296
    .line 297
    invoke-virtual {v5, v6}, Lgba;->c(Lzin;)Lycb;

    .line 298
    .line 299
    .line 300
    move-result-object v5

    .line 301
    iget-object v4, v4, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->t:Lj$/util/concurrent/ConcurrentHashMap;

    .line 302
    .line 303
    invoke-virtual {v4, v12, v15}, Lj$/util/concurrent/ConcurrentHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    invoke-virtual {v13, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 307
    .line 308
    .line 309
    move-object v4, v15

    .line 310
    check-cast v4, Ljava/util/Locale;

    .line 311
    .line 312
    const/4 v5, 0x1

    .line 313
    invoke-direct {v1, v4, v5}, Lgcu;->f(Ljava/util/Locale;I)V

    .line 314
    .line 315
    .line 316
    invoke-interface {v9, v15}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 317
    .line 318
    .line 319
    move-result v4

    .line 320
    if-eqz v4, :cond_d

    .line 321
    .line 322
    iget-object v4, v1, Lgcu;->h:Lgea;

    .line 323
    .line 324
    iget-object v4, v4, Lgea;->b:Ljava/util/Set;

    .line 325
    .line 326
    invoke-interface {v4, v15}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 327
    .line 328
    .line 329
    goto :goto_7

    .line 330
    :cond_b
    move/from16 v21, v5

    .line 331
    .line 332
    move-object/from16 v23, v6

    .line 333
    .line 334
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 335
    .line 336
    iget-object v5, v15, Ljcv;->b:Ljava/lang/Object;

    .line 337
    .line 338
    invoke-interface {v7, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object v6

    .line 342
    invoke-virtual {v4, v6}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 343
    .line 344
    .line 345
    move-result v4

    .line 346
    if-eqz v4, :cond_c

    .line 347
    .line 348
    sget-object v4, Lgbi;->M:Lgbi;

    .line 349
    .line 350
    invoke-static/range {v21 .. v21}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 351
    .line 352
    .line 353
    move-result-object v6

    .line 354
    const/4 v11, 0x1

    .line 355
    new-array v12, v11, [Ljava/lang/Object;

    .line 356
    .line 357
    aput-object v6, v12, v19

    .line 358
    .line 359
    invoke-interface {v0, v4, v12}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 360
    .line 361
    .line 362
    :cond_c
    check-cast v5, Ljava/util/Locale;

    .line 363
    .line 364
    const/4 v4, 0x2

    .line 365
    invoke-direct {v1, v5, v4}, Lgcu;->f(Ljava/util/Locale;I)V

    .line 366
    .line 367
    .line 368
    const/4 v11, 0x1

    .line 369
    :cond_d
    :goto_7
    move/from16 v12, v19

    .line 370
    .line 371
    move/from16 v15, v20

    .line 372
    .line 373
    move/from16 v5, v21

    .line 374
    .line 375
    move-object/from16 v6, v23

    .line 376
    .line 377
    goto/16 :goto_6

    .line 378
    .line 379
    :cond_e
    move/from16 v21, v5

    .line 380
    .line 381
    move-object/from16 v23, v6

    .line 382
    .line 383
    move/from16 v19, v12

    .line 384
    .line 385
    move/from16 v20, v15

    .line 386
    .line 387
    if-eqz v11, :cond_16

    .line 388
    .line 389
    new-instance v4, Ljava/lang/StringBuilder;

    .line 390
    .line 391
    invoke-direct {v4}, Ljava/lang/StringBuilder;-><init>()V

    .line 392
    .line 393
    .line 394
    new-instance v5, Ljava/lang/StringBuilder;

    .line 395
    .line 396
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 397
    .line 398
    .line 399
    invoke-interface/range {v23 .. v23}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 400
    .line 401
    .line 402
    move-result-object v6

    .line 403
    :goto_8
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 404
    .line 405
    .line 406
    move-result v7

    .line 407
    const/16 v9, 0x2c

    .line 408
    .line 409
    if-eqz v7, :cond_f

    .line 410
    .line 411
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object v7

    .line 415
    check-cast v7, Ljava/util/Locale;

    .line 416
    .line 417
    invoke-virtual {v7}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 418
    .line 419
    .line 420
    move-result-object v7

    .line 421
    invoke-virtual {v4, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 422
    .line 423
    .line 424
    invoke-virtual {v4, v9}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 425
    .line 426
    .line 427
    goto :goto_8

    .line 428
    :cond_f
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 429
    .line 430
    .line 431
    move-result-object v6

    .line 432
    :goto_9
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 433
    .line 434
    .line 435
    move-result v7

    .line 436
    if-eqz v7, :cond_11

    .line 437
    .line 438
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 439
    .line 440
    .line 441
    move-result-object v7

    .line 442
    check-cast v7, Ljcv;

    .line 443
    .line 444
    iget-object v10, v7, Ljcv;->a:Ljava/lang/Object;

    .line 445
    .line 446
    if-eqz v10, :cond_10

    .line 447
    .line 448
    iget-object v7, v7, Ljcv;->b:Ljava/lang/Object;

    .line 449
    .line 450
    check-cast v7, Ljava/util/Locale;

    .line 451
    .line 452
    invoke-virtual {v7}, Ljava/util/Locale;->toLanguageTag()Ljava/lang/String;

    .line 453
    .line 454
    .line 455
    move-result-object v7

    .line 456
    invoke-virtual {v5, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 457
    .line 458
    .line 459
    invoke-virtual {v5, v9}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 460
    .line 461
    .line 462
    :cond_10
    goto :goto_9

    .line 463
    :cond_11
    sget-object v6, Lgbi;->T:Lgbi;

    .line 464
    .line 465
    invoke-static/range {v21 .. v21}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 466
    .line 467
    .line 468
    move-result-object v7

    .line 469
    iget-object v8, v8, Lgeh;->a:Landroid/content/Context;

    .line 470
    .line 471
    invoke-static {v8}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 472
    .line 473
    .line 474
    move-result-object v10

    .line 475
    const-string v11, "bundled_delight"

    .line 476
    .line 477
    invoke-virtual {v10, v11}, Lnzo;->f(Ljava/lang/String;)Ljava/util/List;

    .line 478
    .line 479
    .line 480
    move-result-object v10

    .line 481
    new-instance v11, Ljava/lang/StringBuilder;

    .line 482
    .line 483
    invoke-direct {v11}, Ljava/lang/StringBuilder;-><init>()V

    .line 484
    .line 485
    .line 486
    check-cast v10, Lwyx;

    .line 487
    .line 488
    move/from16 v12, v19

    .line 489
    .line 490
    invoke-virtual {v10, v12}, Lwyx;->E(I)Lxfp;

    .line 491
    .line 492
    .line 493
    move-result-object v10

    .line 494
    :goto_a
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 495
    .line 496
    .line 497
    move-result v12

    .line 498
    const/16 v15, 0x21

    .line 499
    .line 500
    if-eqz v12, :cond_13

    .line 501
    .line 502
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 503
    .line 504
    .line 505
    move-result-object v12

    .line 506
    check-cast v12, Lnzr;

    .line 507
    .line 508
    iget-object v9, v12, Lnzr;->d:Ljava/lang/String;

    .line 509
    .line 510
    invoke-virtual {v11, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 511
    .line 512
    .line 513
    new-instance v9, Ljava/io/File;

    .line 514
    .line 515
    iget-object v12, v12, Lnzr;->e:Ljava/lang/String;

    .line 516
    .line 517
    invoke-direct {v9, v12}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 518
    .line 519
    .line 520
    invoke-virtual {v9}, Ljava/io/File;->exists()Z

    .line 521
    .line 522
    .line 523
    move-result v9

    .line 524
    if-nez v9, :cond_12

    .line 525
    .line 526
    invoke-virtual {v11, v15}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 527
    .line 528
    .line 529
    :cond_12
    const/16 v9, 0x2c

    .line 530
    .line 531
    invoke-virtual {v11, v9}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 532
    .line 533
    .line 534
    goto :goto_a

    .line 535
    :cond_13
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 536
    .line 537
    .line 538
    move-result-object v9

    .line 539
    invoke-static {v8}, Lnzo;->a(Landroid/content/Context;)Lnzo;

    .line 540
    .line 541
    .line 542
    move-result-object v8

    .line 543
    const-string v10, "delight"

    .line 544
    .line 545
    invoke-virtual {v8, v10}, Lnzo;->f(Ljava/lang/String;)Ljava/util/List;

    .line 546
    .line 547
    .line 548
    move-result-object v8

    .line 549
    new-instance v10, Ljava/lang/StringBuilder;

    .line 550
    .line 551
    invoke-direct {v10}, Ljava/lang/StringBuilder;-><init>()V

    .line 552
    .line 553
    .line 554
    check-cast v8, Lwyx;

    .line 555
    .line 556
    const/4 v12, 0x0

    .line 557
    invoke-virtual {v8, v12}, Lwyx;->E(I)Lxfp;

    .line 558
    .line 559
    .line 560
    move-result-object v8

    .line 561
    :goto_b
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 562
    .line 563
    .line 564
    move-result v11

    .line 565
    if-eqz v11, :cond_15

    .line 566
    .line 567
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 568
    .line 569
    .line 570
    move-result-object v11

    .line 571
    check-cast v11, Lnzr;

    .line 572
    .line 573
    iget-object v12, v11, Lnzr;->d:Ljava/lang/String;

    .line 574
    .line 575
    invoke-virtual {v10, v12}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 576
    .line 577
    .line 578
    new-instance v12, Ljava/io/File;

    .line 579
    .line 580
    iget-object v11, v11, Lnzr;->e:Ljava/lang/String;

    .line 581
    .line 582
    invoke-direct {v12, v11}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 583
    .line 584
    .line 585
    invoke-virtual {v12}, Ljava/io/File;->exists()Z

    .line 586
    .line 587
    .line 588
    move-result v11

    .line 589
    if-nez v11, :cond_14

    .line 590
    .line 591
    invoke-virtual {v10, v15}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 592
    .line 593
    .line 594
    :cond_14
    const/16 v11, 0x2c

    .line 595
    .line 596
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 597
    .line 598
    .line 599
    goto :goto_b

    .line 600
    :cond_15
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 601
    .line 602
    .line 603
    move-result-object v8

    .line 604
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 605
    .line 606
    .line 607
    move-result-object v4

    .line 608
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 609
    .line 610
    .line 611
    move-result-object v5

    .line 612
    const/4 v10, 0x5

    .line 613
    new-array v10, v10, [Ljava/lang/Object;

    .line 614
    .line 615
    const/16 v19, 0x0

    .line 616
    .line 617
    aput-object v7, v10, v19

    .line 618
    .line 619
    const/16 v22, 0x1

    .line 620
    .line 621
    aput-object v9, v10, v22

    .line 622
    .line 623
    const/16 v17, 0x2

    .line 624
    .line 625
    aput-object v8, v10, v17

    .line 626
    .line 627
    aput-object v4, v10, v16

    .line 628
    .line 629
    aput-object v5, v10, v20

    .line 630
    .line 631
    invoke-interface {v0, v6, v10}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 632
    .line 633
    .line 634
    :cond_16
    sget-object v4, Lgbi;->S:Lgbi;

    .line 635
    .line 636
    invoke-static/range {v21 .. v21}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 637
    .line 638
    .line 639
    move-result-object v5

    .line 640
    const/4 v11, 0x1

    .line 641
    new-array v6, v11, [Ljava/lang/Object;

    .line 642
    .line 643
    const/16 v19, 0x0

    .line 644
    .line 645
    aput-object v5, v6, v19

    .line 646
    .line 647
    invoke-interface {v0, v4, v6}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 648
    .line 649
    .line 650
    sget-object v0, Lorm;->a:Lxhg;

    .line 651
    .line 652
    new-instance v0, Llut;

    .line 653
    .line 654
    new-instance v4, Laccp;

    .line 655
    .line 656
    invoke-static {v13}, Lwyx;->j(Ljava/lang/Iterable;)Lwyx;

    .line 657
    .line 658
    .line 659
    move-result-object v5

    .line 660
    const/4 v12, 0x0

    .line 661
    invoke-direct {v4, v12, v5}, Laccp;-><init>(ZLwyx;)V

    .line 662
    .line 663
    .line 664
    const/4 v5, 0x0

    .line 665
    invoke-direct {v0, v4, v5}, Llut;-><init>(Ljava/lang/Object;[B)V

    .line 666
    .line 667
    .line 668
    new-instance v4, Lcyj;

    .line 669
    .line 670
    const/4 v5, 0x6

    .line 671
    invoke-direct {v4, v14, v5}, Lcyj;-><init>(Ljava/lang/Object;I)V

    .line 672
    .line 673
    .line 674
    sget-object v5, Lyav;->a:Lyav;

    .line 675
    .line 676
    invoke-virtual {v0, v4, v5}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 677
    .line 678
    .line 679
    move-result-object v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 680
    const/4 v11, 0x1

    .line 681
    iput-boolean v11, v1, Lgcu;->a:Z

    .line 682
    .line 683
    return-object v0

    .line 684
    :catchall_0
    move-exception v0

    .line 685
    :try_start_1
    sget-object v4, Lgcu;->b:Lxhg;

    .line 686
    .line 687
    invoke-virtual {v4}, Lxgw;->c()Lxhu;

    .line 688
    .line 689
    .line 690
    move-result-object v4

    .line 691
    check-cast v4, Lxhd;

    .line 692
    .line 693
    invoke-interface {v4, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 694
    .line 695
    .line 696
    move-result-object v4

    .line 697
    check-cast v4, Lxhd;

    .line 698
    .line 699
    const-string v5, "call"

    .line 700
    .line 701
    const/16 v6, 0x8e

    .line 702
    .line 703
    invoke-interface {v4, v2, v5, v6, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 704
    .line 705
    .line 706
    move-result-object v2

    .line 707
    check-cast v2, Lxhd;

    .line 708
    .line 709
    const-string v3, "Failed to load main lm."

    .line 710
    .line 711
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 712
    .line 713
    .line 714
    throw v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 715
    :catchall_1
    move-exception v0

    .line 716
    const/4 v11, 0x1

    .line 717
    iput-boolean v11, v1, Lgcu;->a:Z

    .line 718
    .line 719
    throw v0
.end method
