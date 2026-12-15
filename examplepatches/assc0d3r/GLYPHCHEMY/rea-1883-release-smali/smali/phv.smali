.class public final Lphv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lobz;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Landroid/content/Context;

.field public final c:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

.field public final d:Ljava/util/Map;

.field public final e:Ljava/util/Map;

.field public final f:Lsqe;

.field private final g:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputmethodentry/ImeDefCache"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lphv;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lsqe;Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lazo;

    .line 5
    .line 6
    invoke-direct {v0}, Lazo;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lphv;->d:Ljava/util/Map;

    .line 10
    .line 11
    new-instance v0, Lazo;

    .line 12
    .line 13
    invoke-direct {v0}, Lazo;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lphv;->e:Ljava/util/Map;

    .line 17
    .line 18
    iput-object p1, p0, Lphv;->b:Landroid/content/Context;

    .line 19
    .line 20
    iput-object p2, p0, Lphv;->f:Lsqe;

    .line 21
    .line 22
    iput-object p3, p0, Lphv;->c:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 23
    .line 24
    iput-object p4, p0, Lphv;->g:Lqhw;

    .line 25
    .line 26
    return-void
.end method

.method public static a(Lqer;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;I)V
    .locals 2

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    iput p2, p0, Lqer;->t:I

    .line 4
    .line 5
    :cond_0
    iget-object p2, p0, Lqer;->l:Ljava/lang/String;

    .line 6
    .line 7
    if-nez p2, :cond_1

    .line 8
    .line 9
    iget-object p2, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->d:Ljava/lang/String;

    .line 10
    .line 11
    iput-object p2, p0, Lqer;->l:Ljava/lang/String;

    .line 12
    .line 13
    :cond_1
    iget-object p2, p0, Lqer;->d:Ljava/lang/String;

    .line 14
    .line 15
    const-string v0, "und"

    .line 16
    .line 17
    invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result p2

    .line 21
    if-eqz p2, :cond_2

    .line 22
    .line 23
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->a:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {p0, p1}, Lqer;->k(Ljava/lang/String;)V

    .line 26
    .line 27
    .line 28
    iget-object p2, p0, Lqer;->b:Ljava/lang/String;

    .line 29
    .line 30
    const-string v0, "IME_STRING_ID"

    .line 31
    .line 32
    invoke-static {p2, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-nez v0, :cond_2

    .line 37
    .line 38
    const/4 v0, 0x1

    .line 39
    new-array v0, v0, [Ljava/lang/Object;

    .line 40
    .line 41
    const/4 v1, 0x0

    .line 42
    aput-object p1, v0, v1

    .line 43
    .line 44
    invoke-static {p2, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-virtual {p0, p1}, Lqer;->l(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    :cond_2
    return-void
.end method

.method private final declared-synchronized h()V
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lphv;->e:Ljava/util/Map;

    .line 3
    .line 4
    new-instance v1, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 11
    .line 12
    .line 13
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    const/4 v3, 0x0

    .line 18
    move v4, v3

    .line 19
    :goto_0
    if-ge v4, v2, :cond_1

    .line 20
    .line 21
    invoke-interface {v1, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    check-cast v5, Lycb;

    .line 26
    .line 27
    if-eqz v5, :cond_0

    .line 28
    .line 29
    invoke-interface {v5, v3}, Lycb;->cancel(Z)Z

    .line 30
    .line 31
    .line 32
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    invoke-interface {v0}, Ljava/util/Map;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 36
    .line 37
    .line 38
    monitor-exit p0

    .line 39
    return-void

    .line 40
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 41
    throw v0

    .line 42
    :catchall_0
    move-exception v0

    .line 43
    goto :goto_1
.end method

.method private final declared-synchronized i(Lskw;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;Lyce;)Lycb;
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    const-string v0, "ImeDefCache.getImeDefMapWithCacheCondition"

    .line 3
    .line 4
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    .line 7
    :try_start_1
    iget-object v0, p0, Lphv;->d:Ljava/util/Map;

    .line 8
    .line 9
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lwze;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    new-instance p1, Lybx;

    .line 18
    .line 19
    invoke-direct {p1, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    iget-object v0, p0, Lphv;->e:Ljava/util/Map;

    .line 24
    .line 25
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    check-cast v1, Lycb;

    .line 30
    .line 31
    if-nez v1, :cond_1

    .line 32
    .line 33
    new-instance v1, Lgkv;

    .line 34
    .line 35
    const/4 v2, 0x3

    .line 36
    invoke-direct {v1, p0, p2, p3, v2}, Lgkv;-><init>(Lphv;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;I)V

    .line 37
    .line 38
    .line 39
    invoke-interface {p4, v1}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    invoke-interface {v0, p1, p2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    new-instance p3, Lphu;

    .line 47
    .line 48
    const/4 p4, 0x0

    .line 49
    invoke-direct {p3, p0, p1, p2, p4}, Lphu;-><init>(Lphv;Lskw;Lycb;I)V

    .line 50
    .line 51
    .line 52
    sget-object p1, Lyav;->a:Lyav;

    .line 53
    .line 54
    new-instance p4, Lybp;

    .line 55
    .line 56
    invoke-direct {p4, p2, p3}, Lybp;-><init>(Lycb;Lybn;)V

    .line 57
    .line 58
    .line 59
    invoke-interface {p2, p4, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 60
    .line 61
    .line 62
    move-object p1, p2

    .line 63
    :goto_0
    :try_start_2
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 64
    .line 65
    .line 66
    monitor-exit p0

    .line 67
    move-object v1, p1

    .line 68
    goto :goto_1

    .line 69
    :cond_1
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 70
    .line 71
    .line 72
    monitor-exit p0

    .line 73
    :goto_1
    return-object v1

    .line 74
    :catchall_0
    move-exception p1

    .line 75
    :try_start_4
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 76
    .line 77
    .line 78
    throw p1

    .line 79
    :goto_2
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 80
    throw p1

    .line 81
    :catchall_1
    move-exception p1

    .line 82
    goto :goto_2
.end method


# virtual methods
.method public final declared-synchronized b()V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lphv;->a:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lxhd;

    .line 9
    .line 10
    const-string v1, "com/google/android/libraries/inputmethod/inputmethodentry/ImeDefCache"

    .line 11
    .line 12
    const-string v2, "clear"

    .line 13
    .line 14
    const-string v3, "ImeDefCache.java"

    .line 15
    .line 16
    const/16 v4, 0x138

    .line 17
    .line 18
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const-string v1, "clear()"

    .line 25
    .line 26
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-direct {p0}, Lphv;->h()V

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Lphv;->d:Ljava/util/Map;

    .line 33
    .line 34
    invoke-interface {v0}, Ljava/util/Map;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 35
    .line 36
    .line 37
    monitor-exit p0

    .line 38
    return-void

    .line 39
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 40
    throw v0

    .line 41
    :catchall_0
    move-exception v0

    .line 42
    goto :goto_0
.end method

.method public final c(Lqif;J)V
    .locals 2

    .line 1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    sub-long/2addr v0, p2

    .line 6
    iget-object p0, p0, Lphv;->g:Lqhw;

    .line 7
    .line 8
    invoke-interface {p0, p1, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final declared-synchronized d(Ljava/util/Collection;Ljava/lang/String;)V
    .locals 6

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lphv;->a:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lxhd;

    .line 9
    .line 10
    const-string v1, "com/google/android/libraries/inputmethod/inputmethodentry/ImeDefCache"

    .line 11
    .line 12
    const-string v2, "clearCacheForLanguages"

    .line 13
    .line 14
    const-string v3, "ImeDefCache.java"

    .line 15
    .line 16
    const/16 v4, 0x154

    .line 17
    .line 18
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const-string v1, "clearCacheForLanguages: languagesToClear=%s, conditionName=%s"

    .line 25
    .line 26
    invoke-interface {v0, v1, p1, p2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    new-instance v0, Ljava/util/HashSet;

    .line 30
    .line 31
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 32
    .line 33
    .line 34
    if-eqz p1, :cond_1

    .line 35
    .line 36
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    if-eqz v2, :cond_2

    .line 45
    .line 46
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    check-cast v2, Lskw;

    .line 51
    .line 52
    iget-object v3, p0, Lphv;->e:Ljava/util/Map;

    .line 53
    .line 54
    invoke-interface {v3, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    check-cast v3, Lycb;

    .line 59
    .line 60
    if-eqz v3, :cond_0

    .line 61
    .line 62
    const/4 v4, 0x0

    .line 63
    invoke-interface {v3, v4}, Lycb;->cancel(Z)Z

    .line 64
    .line 65
    .line 66
    invoke-interface {v0, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    :cond_0
    goto :goto_0

    .line 70
    :cond_1
    monitor-enter p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 71
    :try_start_1
    iget-object v1, p0, Lphv;->e:Ljava/util/Map;

    .line 72
    .line 73
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    invoke-interface {v0, v1}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 78
    .line 79
    .line 80
    invoke-direct {p0}, Lphv;->h()V

    .line 81
    .line 82
    .line 83
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 84
    :cond_2
    :try_start_2
    iget-object v1, p0, Lphv;->d:Ljava/util/Map;

    .line 85
    .line 86
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 91
    .line 92
    .line 93
    move-result-object v2

    .line 94
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 95
    .line 96
    .line 97
    move-result v3

    .line 98
    if-eqz v3, :cond_6

    .line 99
    .line 100
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    check-cast v3, Ljava/util/Map$Entry;

    .line 105
    .line 106
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v4

    .line 110
    check-cast v4, Lskw;

    .line 111
    .line 112
    if-eqz p1, :cond_3

    .line 113
    .line 114
    invoke-interface {p1, v4}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v5

    .line 118
    if-eqz v5, :cond_5

    .line 119
    .line 120
    :cond_3
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v3

    .line 124
    check-cast v3, Lwze;

    .line 125
    .line 126
    invoke-virtual {v3}, Lwze;->d()Lwyn;

    .line 127
    .line 128
    .line 129
    move-result-object v3

    .line 130
    invoke-virtual {v3}, Lwyn;->k()Lxfo;

    .line 131
    .line 132
    .line 133
    move-result-object v3

    .line 134
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 135
    .line 136
    .line 137
    move-result v5

    .line 138
    if-eqz v5, :cond_5

    .line 139
    .line 140
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v5

    .line 144
    check-cast v5, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 145
    .line 146
    iget-object v5, v5, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->x:Lwze;

    .line 147
    .line 148
    invoke-virtual {v5, p2}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 149
    .line 150
    .line 151
    move-result v5

    .line 152
    if-eqz v5, :cond_4

    .line 153
    .line 154
    invoke-interface {v0, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 155
    .line 156
    .line 157
    goto :goto_3

    .line 158
    :cond_4
    goto :goto_2

    .line 159
    :cond_5
    :goto_3
    goto :goto_1

    .line 160
    :cond_6
    invoke-interface {v0}, Ljava/util/Set;->isEmpty()Z

    .line 161
    .line 162
    .line 163
    move-result p1

    .line 164
    if-nez p1, :cond_7

    .line 165
    .line 166
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    invoke-interface {p1, v0}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 171
    .line 172
    .line 173
    :cond_7
    monitor-exit p0

    .line 174
    return-void

    .line 175
    :goto_4
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 176
    :try_start_4
    throw p1

    .line 177
    :catchall_0
    move-exception p1

    .line 178
    goto :goto_4

    .line 179
    :goto_5
    monitor-exit p0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 180
    throw p1

    .line 181
    :catchall_1
    move-exception p1

    .line 182
    goto :goto_5
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final e(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;)Lwze;
    .locals 21

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v5, p2

    .line 4
    .line 5
    const-string v0, "ImeDefCache.loadImeDefs"

    .line 6
    .line 7
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    :try_start_0
    new-instance v7, Lwza;

    .line 11
    .line 12
    const/4 v0, 0x4

    .line 13
    invoke-direct {v7, v0}, Lwza;-><init>(I)V

    .line 14
    .line 15
    .line 16
    iget-object v8, v5, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->e:Ljava/util/List;

    .line 17
    .line 18
    iget-object v9, v5, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->g:[I

    .line 19
    .line 20
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 21
    .line 22
    .line 23
    move-result v10

    .line 24
    const/4 v11, 0x0

    .line 25
    move v12, v11

    .line 26
    :goto_0
    if-ge v12, v10, :cond_6

    .line 27
    .line 28
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 29
    .line 30
    .line 31
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 32
    const-string v13, "ImeDefCache.java"

    .line 33
    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    :try_start_1
    sget-object v0, Lphv;->a:Lxhg;

    .line 37
    .line 38
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Lxhd;

    .line 43
    .line 44
    const-string v2, "com/google/android/libraries/inputmethod/inputmethodentry/ImeDefCache"

    .line 45
    .line 46
    const-string v3, "loadImeDefs"

    .line 47
    .line 48
    const/16 v4, 0x194

    .line 49
    .line 50
    invoke-interface {v0, v2, v3, v4, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    check-cast v0, Lxhd;

    .line 55
    .line 56
    const-string v2, "The bundled provider is interrupted for %s"

    .line 57
    .line 58
    iget-object v3, v5, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->a:Ljava/lang/String;

    .line 59
    .line 60
    invoke-interface {v0, v2, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    iget-object v0, v1, Lphv;->f:Lsqe;

    .line 64
    .line 65
    const/16 v2, 0x8

    .line 66
    .line 67
    invoke-virtual {v0, v2}, Lsqe;->g(I)V

    .line 68
    .line 69
    .line 70
    :cond_0
    invoke-interface {v8, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    move-object v14, v0

    .line 75
    check-cast v14, Lqev;

    .line 76
    .line 77
    if-nez v9, :cond_1

    .line 78
    .line 79
    move v6, v11

    .line 80
    goto :goto_1

    .line 81
    :cond_1
    aget v0, v9, v12
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 82
    .line 83
    move v6, v0

    .line 84
    :goto_1
    :try_start_2
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a:Lxhg;

    .line 85
    .line 86
    new-instance v3, Lqer;

    .line 87
    .line 88
    invoke-direct {v3}, Lqer;-><init>()V

    .line 89
    .line 90
    .line 91
    instance-of v0, v14, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    .line 92
    .line 93
    if-eqz v0, :cond_3

    .line 94
    .line 95
    move-object v0, v14

    .line 96
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    .line 97
    .line 98
    iget v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;->a:I

    .line 99
    .line 100
    sget-object v2, Lslj;->a:Ljava/util/Map;

    .line 101
    .line 102
    if-nez v0, :cond_2

    .line 103
    .line 104
    const-string v2, "0"

    .line 105
    .line 106
    goto :goto_2

    .line 107
    :cond_2
    invoke-static {v0}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object v2

    .line 111
    const-string v4, "#0x"

    .line 112
    .line 113
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object v2

    .line 121
    :goto_2
    const-string v4, "ParseImeDef-"

    .line 122
    .line 123
    invoke-virtual {v4, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v2

    .line 127
    new-instance v15, Lrxm;

    .line 128
    .line 129
    invoke-direct {v15, v2}, Lrxm;-><init>(Ljava/lang/String;)V
    :try_end_2
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 130
    .line 131
    .line 132
    :try_start_3
    new-instance v2, Lphr;

    .line 133
    .line 134
    move-object/from16 v4, p3

    .line 135
    .line 136
    invoke-direct/range {v2 .. v7}, Lphr;-><init>(Lqer;Lysr;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;ILwza;)V

    .line 137
    .line 138
    .line 139
    move-object/from16 v3, p1

    .line 140
    .line 141
    move-object/from16 v4, p3

    .line 142
    .line 143
    invoke-static {v3, v0, v4, v2}, Ltux;->i(Landroid/content/Context;ILysr;Ltuw;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 144
    .line 145
    .line 146
    :try_start_4
    invoke-virtual {v15}, Lrxm;->close()V
    :try_end_4
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_4 .. :try_end_4} :catch_1
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 147
    .line 148
    .line 149
    goto :goto_6

    .line 150
    :catchall_0
    move-exception v0

    .line 151
    move-object v2, v0

    .line 152
    :try_start_5
    invoke-virtual {v15}, Lrxm;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 153
    .line 154
    .line 155
    goto :goto_3

    .line 156
    :catchall_1
    move-exception v0

    .line 157
    :try_start_6
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 158
    .line 159
    .line 160
    :goto_3
    throw v2

    .line 161
    :cond_3
    instance-of v0, v14, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Provider;

    .line 162
    .line 163
    if-eqz v0, :cond_5

    .line 164
    .line 165
    move-object v0, v14

    .line 166
    check-cast v0, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Provider;

    .line 167
    .line 168
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Provider;->a:Lqeu;

    .line 169
    .line 170
    invoke-interface {v0}, Lqeu;->a()Lwze;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    new-instance v2, Lphs;

    .line 175
    .line 176
    invoke-direct {v2, v5, v6, v7}, Lphs;-><init>(Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;ILwza;)V

    .line 177
    .line 178
    .line 179
    invoke-static {v0, v2}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V
    :try_end_6
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_6 .. :try_end_6} :catch_1
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 180
    .line 181
    .line 182
    goto :goto_6

    .line 183
    :catch_0
    move-exception v0

    .line 184
    goto :goto_4

    .line 185
    :catch_1
    move-exception v0

    .line 186
    :goto_4
    move-object/from16 v20, v0

    .line 187
    .line 188
    :try_start_7
    instance-of v0, v14, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    .line 189
    .line 190
    if-eqz v0, :cond_4

    .line 191
    .line 192
    check-cast v14, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;

    .line 193
    .line 194
    iget v0, v14, Lcom/google/android/libraries/inputmethod/metadata/ImeSource$Xml;->a:I

    .line 195
    .line 196
    goto :goto_5

    .line 197
    :cond_4
    move v0, v11

    .line 198
    :goto_5
    sget-object v2, Lphv;->a:Lxhg;

    .line 199
    .line 200
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 201
    .line 202
    .line 203
    move-result-object v2

    .line 204
    const-string v16, "com/google/android/libraries/inputmethod/inputmethodentry/ImeDefCache"

    .line 205
    .line 206
    const-string v17, "loadImeDefs"

    .line 207
    .line 208
    const-string v14, "Failed to load an ime from resource file: %s"

    .line 209
    .line 210
    invoke-static {v0}, Lslj;->l(I)Ljava/lang/String;

    .line 211
    .line 212
    .line 213
    move-result-object v15

    .line 214
    const/16 v18, 0x1a6

    .line 215
    .line 216
    move-object/from16 v19, v13

    .line 217
    .line 218
    move-object v13, v2

    .line 219
    invoke-static/range {v13 .. v20}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 220
    .line 221
    .line 222
    iget-object v0, v1, Lphv;->f:Lsqe;

    .line 223
    .line 224
    const/16 v2, 0x9

    .line 225
    .line 226
    invoke-virtual {v0, v2}, Lsqe;->g(I)V

    .line 227
    .line 228
    .line 229
    :cond_5
    :goto_6
    add-int/lit8 v12, v12, 0x1

    .line 230
    .line 231
    goto/16 :goto_0

    .line 232
    .line 233
    :cond_6
    const/4 v0, 0x1

    .line 234
    invoke-virtual {v7, v0}, Lwza;->f(Z)Lwze;

    .line 235
    .line 236
    .line 237
    move-result-object v0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 238
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 239
    .line 240
    .line 241
    return-object v0

    .line 242
    :catchall_2
    move-exception v0

    .line 243
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 244
    .line 245
    .line 246
    throw v0
.end method

.method public final f(Lskw;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;Lyce;)Lycb;
    .locals 1

    .line 1
    const-string v0, "ImeDefCache.getImeDefMap"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-direct {p0, p1, p2, p3, p4}, Lphv;->i(Lskw;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;Lyce;)Lycb;

    .line 7
    .line 8
    .line 9
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 10
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 11
    .line 12
    .line 13
    return-object p0

    .line 14
    :catchall_0
    move-exception p0

    .line 15
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 16
    .line 17
    .line 18
    throw p0
.end method

.method public final g(Lskw;Lysr;Lyce;)Lycb;
    .locals 6

    .line 1
    sget-object v0, Lrxk;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const-string v1, "ImeDefCache.getImeDefsMapSkipCache"

    .line 8
    .line 9
    invoke-static {v1, v0}, Lrxk;->b(Ljava/lang/String;I)V

    .line 10
    .line 11
    .line 12
    iget-object v2, p0, Lphv;->c:Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;

    .line 13
    .line 14
    invoke-virtual {v2, p1}, Lcom/google/android/libraries/inputmethod/metadata/ImeListDef;->c(Lskw;)Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    const/4 v3, 0x4

    .line 19
    if-eqz v2, :cond_0

    .line 20
    .line 21
    iget-object v4, v2, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->e:Ljava/util/List;

    .line 22
    .line 23
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    if-nez v4, :cond_0

    .line 28
    .line 29
    new-instance p1, Lgkv;

    .line 30
    .line 31
    invoke-direct {p1, p0, v2, p2, v3}, Lgkv;-><init>(Lphv;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;Lysr;I)V

    .line 32
    .line 33
    .line 34
    invoke-interface {p3, p1}, Lyce;->hW(Ljava/util/concurrent/Callable;)Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    new-instance p2, Lpht;

    .line 39
    .line 40
    const/4 p3, 0x0

    .line 41
    invoke-direct {p2, p0, v0, p3}, Lpht;-><init>(Lphv;II)V

    .line 42
    .line 43
    .line 44
    sget-object p0, Lyav;->a:Lyav;

    .line 45
    .line 46
    invoke-interface {p1, p2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    sget-object p2, Lphv;->a:Lxhg;

    .line 51
    .line 52
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    check-cast p2, Lxhd;

    .line 57
    .line 58
    const/16 p3, 0xb6

    .line 59
    .line 60
    const-string v2, "ImeDefCache.java"

    .line 61
    .line 62
    const-string v4, "com/google/android/libraries/inputmethod/inputmethodentry/ImeDefCache"

    .line 63
    .line 64
    const-string v5, "getImeDefsMapSkipCache"

    .line 65
    .line 66
    invoke-interface {p2, v4, v5, p3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 67
    .line 68
    .line 69
    move-result-object p2

    .line 70
    check-cast p2, Lxhd;

    .line 71
    .line 72
    const-string p3, "There are no ImeDef resources defined for %s"

    .line 73
    .line 74
    invoke-interface {p2, p3, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    iget-object p0, p0, Lphv;->f:Lsqe;

    .line 78
    .line 79
    invoke-virtual {p0, v3}, Lsqe;->g(I)V

    .line 80
    .line 81
    .line 82
    invoke-static {v1, v0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 83
    .line 84
    .line 85
    sget-object p1, Lybx;->a:Lycb;

    .line 86
    .line 87
    :goto_0
    return-object p1
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
