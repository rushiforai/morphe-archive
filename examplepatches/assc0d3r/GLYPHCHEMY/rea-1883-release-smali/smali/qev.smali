.class public Lqev;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static A(J)Z
    .locals 2

    .line 1
    const-wide/16 v0, 0x1

    .line 2
    .line 3
    and-long/2addr p0, v0

    .line 4
    cmp-long p0, p0, v0

    .line 5
    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method

.method public static B(Ljava/lang/String;J)V
    .locals 4

    .line 1
    sget-object v0, Lqgd;->b:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->lock()V

    .line 8
    .line 9
    .line 10
    :try_start_0
    sget-object v0, Lqgd;->c:Ljava/util/HashMap;

    .line 11
    .line 12
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-interface {v0, p0, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    sget-object v0, Lqgd;->d:Lbah;

    .line 20
    .line 21
    invoke-virtual {v0, p1, p2, p0}, Lbah;->g(JLjava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    const-wide/16 v2, -0x1

    .line 25
    .line 26
    add-long/2addr v2, p1

    .line 27
    and-long/2addr p1, v2

    .line 28
    const-wide/16 v2, 0x0

    .line 29
    .line 30
    cmp-long p0, p1, v2

    .line 31
    .line 32
    if-eqz p0, :cond_0

    .line 33
    .line 34
    sget-object p0, Lqgd;->e:Ljava/util/ArrayList;

    .line 35
    .line 36
    invoke-virtual {p0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 37
    .line 38
    .line 39
    :cond_0
    sget-object p0, Lqgd;->b:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 40
    .line 41
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 46
    .line 47
    .line 48
    return-void

    .line 49
    :catchall_0
    move-exception p0

    .line 50
    sget-object p1, Lqgd;->b:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 51
    .line 52
    invoke-virtual {p1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->writeLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    invoke-virtual {p1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$WriteLock;->unlock()V

    .line 57
    .line 58
    .line 59
    throw p0
.end method

.method public static C(Ljava/lang/String;)J
    .locals 8

    .line 1
    sget-object v0, Lqgd;->P:Lacth;

    .line 2
    .line 3
    invoke-interface {v0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const-wide/16 v1, 0x0

    .line 17
    .line 18
    if-nez v0, :cond_4

    .line 19
    .line 20
    if-nez p0, :cond_0

    .line 21
    .line 22
    invoke-static {}, Lacyo;->g()V

    .line 23
    .line 24
    .line 25
    :cond_0
    sget-object v0, Lqgd;->b:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 26
    .line 27
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    invoke-virtual {v3}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->lock()V

    .line 32
    .line 33
    .line 34
    :try_start_0
    sget-object v3, Lqgd;->Q:Lwsg;

    .line 35
    .line 36
    sget-object v4, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 37
    .line 38
    const-string v5, "US"

    .line 39
    .line 40
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0, v4}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v4

    .line 47
    const-string v5, "toUpperCase(...)"

    .line 48
    .line 49
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v3, v4}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    move-wide v4, v1

    .line 61
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 62
    .line 63
    .line 64
    move-result v6

    .line 65
    if-eqz v6, :cond_2

    .line 66
    .line 67
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v6

    .line 71
    const-string v7, "next(...)"

    .line 72
    .line 73
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    check-cast v6, Ljava/lang/String;

    .line 77
    .line 78
    sget-object v7, Lqgd;->c:Ljava/util/HashMap;

    .line 79
    .line 80
    invoke-virtual {v7, v6}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    check-cast v6, Ljava/lang/Long;

    .line 85
    .line 86
    if-eqz v6, :cond_1

    .line 87
    .line 88
    invoke-virtual {v6}, Ljava/lang/Long;->longValue()J

    .line 89
    .line 90
    .line 91
    move-result-wide v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 92
    or-long/2addr v4, v6

    .line 93
    :cond_1
    goto :goto_0

    .line 94
    :cond_2
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 99
    .line 100
    .line 101
    cmp-long v0, v4, v1

    .line 102
    .line 103
    if-nez v0, :cond_3

    .line 104
    .line 105
    sget-object v0, Lqgd;->a:Lxhg;

    .line 106
    .line 107
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    const/16 v3, 0x1d3

    .line 112
    .line 113
    const-string v4, "KeyboardState.kt"

    .line 114
    .line 115
    const-string v5, "com/google/android/libraries/inputmethod/metadata/KeyboardState$Companion"

    .line 116
    .line 117
    const-string v6, "getStateFromString"

    .line 118
    .line 119
    invoke-interface {v0, v5, v6, v3, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    check-cast v0, Lxhd;

    .line 124
    .line 125
    const-string v3, "Undefined Keyboard State: %s"

    .line 126
    .line 127
    invoke-interface {v0, v3, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 128
    .line 129
    .line 130
    goto :goto_1

    .line 131
    :cond_3
    move-wide v1, v4

    .line 132
    goto :goto_1

    .line 133
    :catchall_0
    move-exception p0

    .line 134
    sget-object v0, Lqgd;->b:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 135
    .line 136
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-virtual {v0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 141
    .line 142
    .line 143
    throw p0

    .line 144
    :cond_4
    :goto_1
    return-wide v1
.end method

.method public static D(JLjava/lang/String;)Ljava/lang/String;
    .locals 11

    .line 1
    sget-object v0, Lqgd;->P:Lacth;

    .line 2
    .line 3
    invoke-interface {v0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    new-instance v0, Ljava/lang/StringBuilder;

    .line 13
    .line 14
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 15
    .line 16
    .line 17
    const-wide/16 v1, 0x0

    .line 18
    .line 19
    cmp-long v3, p0, v1

    .line 20
    .line 21
    if-eqz v3, :cond_5

    .line 22
    .line 23
    const-wide/16 v3, 0x6000

    .line 24
    .line 25
    and-long/2addr v3, p0

    .line 26
    const-wide/16 v5, -0x6001

    .line 27
    .line 28
    and-long/2addr p0, v5

    .line 29
    if-nez p2, :cond_0

    .line 30
    .line 31
    const-string p2, "+"

    .line 32
    .line 33
    :cond_0
    sget-object v5, Lqgd;->b:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 34
    .line 35
    invoke-virtual {v5}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    invoke-virtual {v5}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->lock()V

    .line 40
    .line 41
    .line 42
    :try_start_0
    sget-object v5, Lqgd;->e:Ljava/util/ArrayList;

    .line 43
    .line 44
    invoke-static {v5}, Lwcs;->ac(Ljava/util/List;)Ljava/util/List;

    .line 45
    .line 46
    .line 47
    move-result-object v5

    .line 48
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 49
    .line 50
    .line 51
    move-result-object v5

    .line 52
    const/4 v6, 0x1

    .line 53
    :goto_0
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 54
    .line 55
    .line 56
    move-result v7

    .line 57
    if-eqz v7, :cond_2

    .line 58
    .line 59
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v7

    .line 63
    const-string v8, "next(...)"

    .line 64
    .line 65
    invoke-static {v7, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    check-cast v7, Ljava/lang/Number;

    .line 69
    .line 70
    invoke-virtual {v7}, Ljava/lang/Number;->longValue()J

    .line 71
    .line 72
    .line 73
    move-result-wide v7

    .line 74
    and-long v9, v7, p0

    .line 75
    .line 76
    cmp-long v9, v9, v7

    .line 77
    .line 78
    if-nez v9, :cond_1

    .line 79
    .line 80
    invoke-static {v0, v7, v8, p2, v6}, Lqev;->T(Ljava/lang/StringBuilder;JLjava/lang/String;Z)Z

    .line 81
    .line 82
    .line 83
    move-result v6

    .line 84
    :cond_1
    goto :goto_0

    .line 85
    :cond_2
    :goto_1
    cmp-long v5, p0, v1

    .line 86
    .line 87
    if-eqz v5, :cond_3

    .line 88
    .line 89
    const-wide/16 v7, -0x1

    .line 90
    .line 91
    add-long/2addr v7, p0

    .line 92
    and-long/2addr v7, p0

    .line 93
    xor-long/2addr p0, v7

    .line 94
    invoke-static {v0, p0, p1, p2, v6}, Lqev;->T(Ljava/lang/StringBuilder;JLjava/lang/String;Z)Z

    .line 95
    .line 96
    .line 97
    move-result v6

    .line 98
    move-wide p0, v7

    .line 99
    goto :goto_1

    .line 100
    :cond_3
    cmp-long p0, v3, v1

    .line 101
    .line 102
    if-eqz p0, :cond_4

    .line 103
    .line 104
    invoke-static {v0, v3, v4, p2, v6}, Lqev;->T(Ljava/lang/StringBuilder;JLjava/lang/String;Z)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 105
    .line 106
    .line 107
    :cond_4
    sget-object p0, Lqgd;->b:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 108
    .line 109
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    invoke-virtual {p0}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 114
    .line 115
    .line 116
    goto :goto_2

    .line 117
    :catchall_0
    move-exception p0

    .line 118
    sget-object p1, Lqgd;->b:Ljava/util/concurrent/locks/ReentrantReadWriteLock;

    .line 119
    .line 120
    invoke-virtual {p1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock;->readLock()Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    invoke-virtual {p1}, Ljava/util/concurrent/locks/ReentrantReadWriteLock$ReadLock;->unlock()V

    .line 125
    .line 126
    .line 127
    throw p0

    .line 128
    :cond_5
    :goto_2
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    return-object p0
.end method

.method public static E(Landroid/content/Context;)Lqfy;
    .locals 4

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "context"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    sget-object v0, Lqfy;->d:Lqfy;

    .line 9
    .line 10
    if-nez v0, :cond_2

    .line 11
    .line 12
    const-class v0, Lqfy;

    .line 13
    .line 14
    monitor-enter v0

    .line 15
    :try_start_0
    sget-object v1, Lqfy;->d:Lqfy;

    .line 16
    .line 17
    if-nez v1, :cond_1

    .line 18
    .line 19
    new-instance v1, Lqfy;

    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    const-string v2, "getApplicationContext(...)"

    .line 26
    .line 27
    invoke-static {p0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    iget-object v2, v2, Lnqa;->b:Lycf;

    .line 35
    .line 36
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    iget-object v3, v3, Lnqa;->d:Lycf;

    .line 41
    .line 42
    invoke-direct {v1, p0, v2, v3}, Lqfy;-><init>(Landroid/content/Context;Lyce;Lyce;)V

    .line 43
    .line 44
    .line 45
    sput-object v1, Lqfy;->d:Lqfy;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 46
    .line 47
    :cond_1
    monitor-exit v0

    .line 48
    move-object v0, v1

    .line 49
    :cond_2
    return-object v0

    .line 50
    :catchall_0
    move-exception p0

    .line 51
    monitor-exit v0

    .line 52
    throw p0
.end method

.method public static F(Lqfw;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Ljava/lang/Throwable;)V
    .locals 5

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object v0, Lqfy;->a:Lxhg;

    .line 4
    .line 5
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Lxhd;

    .line 10
    .line 11
    invoke-interface {v0, p2}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/16 v1, 0x23b

    .line 16
    .line 17
    const-string v2, "KeyboardDefManager.kt"

    .line 18
    .line 19
    const-string v3, "com/google/android/libraries/inputmethod/metadata/KeyboardDefManager$Companion"

    .line 20
    .line 21
    const-string v4, "handleKeyboardDefResult"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "Error when loading keyboard def"

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    if-eqz p0, :cond_3

    .line 35
    .line 36
    :try_start_0
    invoke-interface {p0, p1}, Lqfw;->b(Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :catch_0
    move-exception p0

    .line 41
    if-eqz p2, :cond_2

    .line 42
    .line 43
    invoke-virtual {p0}, Ljava/lang/RuntimeException;->getCause()Ljava/lang/Throwable;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    if-nez p1, :cond_1

    .line 48
    .line 49
    invoke-virtual {p0, p2}, Ljava/lang/RuntimeException;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    if-nez p1, :cond_2

    .line 54
    .line 55
    invoke-static {}, Lacyo;->g()V

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_1
    invoke-static {p0, p2}, Lzyn;->d(Ljava/lang/Throwable;Ljava/lang/Throwable;)V

    .line 60
    .line 61
    .line 62
    :cond_2
    :goto_0
    new-instance p1, Ljava/lang/AssertionError;

    .line 63
    .line 64
    invoke-virtual {p0}, Ljava/lang/RuntimeException;->getMessage()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object p2

    .line 68
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p2

    .line 72
    const-string v0, "Exception from receiver.onKeyboardDefReady(): "

    .line 73
    .line 74
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object p2

    .line 78
    invoke-direct {p1, p2, p0}, Ljava/lang/AssertionError;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 79
    .line 80
    .line 81
    throw p1

    .line 82
    :cond_3
    :goto_1
    return-void
.end method

.method public static G(Lsgp;Lsgp;)Lsgp;
    .locals 7

    .line 1
    sget-object v0, Lsgp;->a:Lsgp;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const-string v2, "builder"

    .line 8
    .line 9
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    new-instance v2, Lsgn;

    .line 13
    .line 14
    invoke-direct {v2, v1}, Lsgn;-><init>(Laawz;)V

    .line 15
    .line 16
    .line 17
    if-nez p1, :cond_0

    .line 18
    .line 19
    if-nez p0, :cond_3

    .line 20
    .line 21
    const-string p0, "getDefaultInstance(...)"

    .line 22
    .line 23
    invoke-static {v0, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    move-object p0, v0

    .line 27
    return-object p0

    .line 28
    :cond_0
    if-nez p0, :cond_1

    .line 29
    .line 30
    move-object p0, p1

    .line 31
    goto :goto_1

    .line 32
    :cond_1
    iget-object v0, p0, Lsgp;->b:Laayf;

    .line 33
    .line 34
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    iget-object v1, p1, Lsgp;->b:Laayf;

    .line 43
    .line 44
    invoke-static {v1}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    invoke-static {v0, v1}, Lzws;->W(Ljava/util/Set;Ljava/lang/Iterable;)Ljava/util/Set;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 57
    .line 58
    const/16 v3, 0xa

    .line 59
    .line 60
    invoke-static {v0, v3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 61
    .line 62
    .line 63
    move-result v3

    .line 64
    invoke-static {v3}, Lzws;->Y(I)I

    .line 65
    .line 66
    .line 67
    move-result v3

    .line 68
    const/16 v4, 0x10

    .line 69
    .line 70
    invoke-static {v3, v4}, Lacyo;->r(II)I

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    invoke-direct {v1, v3}, Ljava/util/LinkedHashMap;-><init>(I)V

    .line 75
    .line 76
    .line 77
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 78
    .line 79
    .line 80
    move-result-object v0

    .line 81
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 82
    .line 83
    .line 84
    move-result v3

    .line 85
    if-eqz v3, :cond_2

    .line 86
    .line 87
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    move-object v4, v3

    .line 92
    check-cast v4, Ljava/lang/String;

    .line 93
    .line 94
    iget-object v5, p0, Lsgp;->b:Laayf;

    .line 95
    .line 96
    invoke-static {v5}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    invoke-interface {v5, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v5

    .line 104
    check-cast v5, Lsgo;

    .line 105
    .line 106
    iget-object v6, p1, Lsgp;->b:Laayf;

    .line 107
    .line 108
    invoke-static {v6}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 109
    .line 110
    .line 111
    move-result-object v6

    .line 112
    invoke-interface {v6, v4}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v4

    .line 116
    check-cast v4, Lsgo;

    .line 117
    .line 118
    invoke-static {v5, v4}, Lqev;->H(Lsgo;Lsgo;)Lsgo;

    .line 119
    .line 120
    .line 121
    move-result-object v4

    .line 122
    invoke-interface {v1, v3, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_2
    new-instance p0, Lkmx;

    .line 127
    .line 128
    const/16 p1, 0x8

    .line 129
    .line 130
    invoke-direct {p0, v2, p1}, Lkmx;-><init>(Ljava/lang/Object;I)V

    .line 131
    .line 132
    .line 133
    new-instance p1, Ljub;

    .line 134
    .line 135
    const/16 v0, 0x9

    .line 136
    .line 137
    invoke-direct {p1, p0, v0}, Ljub;-><init>(Ljava/lang/Object;I)V

    .line 138
    .line 139
    .line 140
    invoke-static {v1, p1}, Lj$/util/Map$-EL;->forEach(Ljava/util/Map;Ljava/util/function/BiConsumer;)V

    .line 141
    .line 142
    .line 143
    iget-object p0, v2, Lsgn;->a:Laawz;

    .line 144
    .line 145
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 146
    .line 147
    .line 148
    move-result-object p0

    .line 149
    const-string p1, "build(...)"

    .line 150
    .line 151
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    check-cast p0, Lsgp;

    .line 155
    .line 156
    :cond_3
    :goto_1
    return-object p0
.end method

.method public static H(Lsgo;Lsgo;)Lsgo;
    .locals 7

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    move-object p0, p1

    .line 4
    return-object p0

    .line 5
    :cond_0
    if-eqz p1, :cond_c

    .line 6
    .line 7
    iget-object v0, p0, Lsgo;->c:Ljava/lang/String;

    .line 8
    .line 9
    iget-object v1, p1, Lsgo;->c:Ljava/lang/String;

    .line 10
    .line 11
    invoke-static {v0, v1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_d

    .line 16
    .line 17
    sget-object v0, Lsgo;->a:Lsgo;

    .line 18
    .line 19
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {v0}, Lnrp;->Q(Laawz;)Lsgm;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iget-object v1, p0, Lsgo;->c:Ljava/lang/String;

    .line 28
    .line 29
    const-string v2, "getKey(...)"

    .line 30
    .line 31
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0, v1}, Lsgm;->f(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    iget v1, p0, Lsgo;->d:I

    .line 38
    .line 39
    iget v2, p1, Lsgo;->d:I

    .line 40
    .line 41
    add-int/2addr v1, v2

    .line 42
    invoke-virtual {v0, v1}, Lsgm;->c(I)V

    .line 43
    .line 44
    .line 45
    iget-object v1, p0, Lsgo;->e:Laazg;

    .line 46
    .line 47
    if-nez v1, :cond_1

    .line 48
    .line 49
    sget-object v1, Laazg;->a:Laazg;

    .line 50
    .line 51
    :cond_1
    const-string v2, "getFirstUsageTimestamp(...)"

    .line 52
    .line 53
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    iget-object v3, p1, Lsgo;->e:Laazg;

    .line 57
    .line 58
    if-nez v3, :cond_2

    .line 59
    .line 60
    sget-object v3, Laazg;->a:Laazg;

    .line 61
    .line 62
    :cond_2
    invoke-static {v3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    invoke-static {v1}, Laats;->e(Laazg;)Lj$/time/Instant;

    .line 66
    .line 67
    .line 68
    move-result-object v2

    .line 69
    invoke-static {v3}, Laats;->e(Laazg;)Lj$/time/Instant;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    invoke-virtual {v2, v4}, Lj$/time/Instant;->compareTo(Lj$/time/Instant;)I

    .line 74
    .line 75
    .line 76
    move-result v2

    .line 77
    if-ltz v2, :cond_3

    .line 78
    .line 79
    move-object v1, v3

    .line 80
    :cond_3
    invoke-virtual {v0, v1}, Lsgm;->d(Laazg;)V

    .line 81
    .line 82
    .line 83
    iget-wide v1, p0, Lsgo;->f:J

    .line 84
    .line 85
    iget-wide v3, p1, Lsgo;->f:J

    .line 86
    .line 87
    invoke-static {v1, v2, v3, v4}, Ljava/lang/Math;->min(JJ)J

    .line 88
    .line 89
    .line 90
    move-result-wide v1

    .line 91
    invoke-virtual {v0, v1, v2}, Lsgm;->e(J)V

    .line 92
    .line 93
    .line 94
    iget-object v1, p0, Lsgo;->g:Laazg;

    .line 95
    .line 96
    if-nez v1, :cond_4

    .line 97
    .line 98
    sget-object v1, Laazg;->a:Laazg;

    .line 99
    .line 100
    :cond_4
    const-string v2, "getLastUsageTimestamp(...)"

    .line 101
    .line 102
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    iget-object v3, p1, Lsgo;->g:Laazg;

    .line 106
    .line 107
    if-nez v3, :cond_5

    .line 108
    .line 109
    sget-object v3, Laazg;->a:Laazg;

    .line 110
    .line 111
    :cond_5
    invoke-static {v3, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    invoke-static {v1}, Laats;->e(Laazg;)Lj$/time/Instant;

    .line 115
    .line 116
    .line 117
    move-result-object v2

    .line 118
    invoke-static {v3}, Laats;->e(Laazg;)Lj$/time/Instant;

    .line 119
    .line 120
    .line 121
    move-result-object v4

    .line 122
    invoke-virtual {v2, v4}, Lj$/time/Instant;->compareTo(Lj$/time/Instant;)I

    .line 123
    .line 124
    .line 125
    move-result v2

    .line 126
    if-gtz v2, :cond_6

    .line 127
    .line 128
    move-object v1, v3

    .line 129
    :cond_6
    invoke-virtual {v0, v1}, Lsgm;->g(Laazg;)V

    .line 130
    .line 131
    .line 132
    iget-wide v1, p0, Lsgo;->h:J

    .line 133
    .line 134
    iget-wide v3, p1, Lsgo;->h:J

    .line 135
    .line 136
    invoke-static {v1, v2, v3, v4}, Ljava/lang/Math;->max(JJ)J

    .line 137
    .line 138
    .line 139
    move-result-wide v1

    .line 140
    invoke-virtual {v0, v1, v2}, Lsgm;->h(J)V

    .line 141
    .line 142
    .line 143
    new-instance v1, Ljava/util/ArrayList;

    .line 144
    .line 145
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 146
    .line 147
    .line 148
    const/4 v2, 0x0

    .line 149
    :goto_0
    const/16 v3, 0x24

    .line 150
    .line 151
    if-ge v2, v3, :cond_9

    .line 152
    .line 153
    invoke-virtual {v0}, Lsgm;->b()Laazg;

    .line 154
    .line 155
    .line 156
    move-result-object v3

    .line 157
    const-string v4, "<this>"

    .line 158
    .line 159
    if-nez v3, :cond_7

    .line 160
    .line 161
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    :cond_7
    invoke-static {v3}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 165
    .line 166
    .line 167
    move-result-object v3

    .line 168
    const-string v5, "toJavaInstant(...)"

    .line 169
    .line 170
    invoke-static {v3, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    invoke-static {p0, v3, v2}, Lqev;->U(Lsgo;Lj$/time/Instant;I)I

    .line 174
    .line 175
    .line 176
    move-result v3

    .line 177
    invoke-virtual {v0}, Lsgm;->b()Laazg;

    .line 178
    .line 179
    .line 180
    move-result-object v6

    .line 181
    if-nez v6, :cond_8

    .line 182
    .line 183
    invoke-static {v4}, Lacyo;->i(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    :cond_8
    invoke-static {v6}, Laatr;->i(Laazg;)Lj$/time/Instant;

    .line 187
    .line 188
    .line 189
    move-result-object v4

    .line 190
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    invoke-static {p1, v4, v2}, Lqev;->U(Lsgo;Lj$/time/Instant;I)I

    .line 194
    .line 195
    .line 196
    move-result v4

    .line 197
    add-int/2addr v3, v4

    .line 198
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 199
    .line 200
    .line 201
    move-result-object v3

    .line 202
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    add-int/lit8 v2, v2, 0x1

    .line 206
    .line 207
    goto :goto_0

    .line 208
    :cond_9
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 209
    .line 210
    .line 211
    move-result p0

    .line 212
    if-nez p0, :cond_b

    .line 213
    .line 214
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 215
    .line 216
    .line 217
    move-result p0

    .line 218
    invoke-interface {v1, p0}, Ljava/util/List;->listIterator(I)Ljava/util/ListIterator;

    .line 219
    .line 220
    .line 221
    move-result-object p0

    .line 222
    :goto_1
    invoke-interface {p0}, Ljava/util/ListIterator;->hasPrevious()Z

    .line 223
    .line 224
    .line 225
    move-result p1

    .line 226
    if-eqz p1, :cond_b

    .line 227
    .line 228
    invoke-interface {p0}, Ljava/util/ListIterator;->previous()Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object p1

    .line 232
    check-cast p1, Ljava/lang/Number;

    .line 233
    .line 234
    invoke-virtual {p1}, Ljava/lang/Number;->intValue()I

    .line 235
    .line 236
    .line 237
    move-result p1

    .line 238
    if-eqz p1, :cond_a

    .line 239
    .line 240
    invoke-interface {p0}, Ljava/util/ListIterator;->nextIndex()I

    .line 241
    .line 242
    .line 243
    move-result p0

    .line 244
    add-int/lit8 p0, p0, 0x1

    .line 245
    .line 246
    invoke-static {v1, p0}, Lzws;->bb(Ljava/lang/Iterable;I)Ljava/util/List;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    goto :goto_2

    .line 251
    :cond_a
    goto :goto_1

    .line 252
    :cond_b
    sget-object p0, Lacuo;->a:Lacuo;

    .line 253
    .line 254
    :goto_2
    invoke-virtual {v0}, Lsgm;->j()V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v0, p0}, Lsgm;->i(Ljava/lang/Iterable;)V

    .line 258
    .line 259
    .line 260
    invoke-virtual {v0}, Lsgm;->a()Lsgo;

    .line 261
    .line 262
    .line 263
    move-result-object p0

    .line 264
    :cond_c
    return-object p0

    .line 265
    :cond_d
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 266
    .line 267
    const-string p1, "Failed requirement."

    .line 268
    .line 269
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    throw p0
.end method

.method public static synthetic I(Landroid/os/Bundle;Ljava/lang/String;Llct;)Ljava/lang/Object;
    .locals 1

    .line 1
    const-class v0, Llcs;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p0, v0}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V

    .line 8
    .line 9
    .line 10
    iget-object p2, p2, Llct;->a:Ljava/lang/String;

    .line 11
    .line 12
    const-string v0, "java.lang.Void"

    .line 13
    .line 14
    invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    const/4 p0, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const-string v0, "com.google.android.libraries.inputmethod.usagestore.proto.UsageStoreProto.UsageStore"

    .line 23
    .line 24
    invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    invoke-virtual {p0, p1}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Llcz;

    .line 35
    .line 36
    iget-object p0, p0, Llcz;->a:Lsgp;

    .line 37
    .line 38
    :goto_0
    return-object p0

    .line 39
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 40
    .line 41
    const-string p1, "Type "

    .line 42
    .line 43
    const-string v0, " cannot be read from Bundle"

    .line 44
    .line 45
    invoke-static {p2, p1, v0}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0
.end method

.method public static synthetic J(Landroid/os/Parcel;Llct;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object p1, p1, Llct;->a:Ljava/lang/String;

    .line 2
    .line 3
    const-string v0, "java.lang.Void"

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const-string v0, "com.google.android.libraries.inputmethod.usagestore.proto.UsageStoreProto.UsageStore"

    .line 14
    .line 15
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    const-class p1, Llcs;

    .line 22
    .line 23
    invoke-virtual {p1}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    invoke-virtual {p0, p1}, Landroid/os/Parcel;->readParcelable(Ljava/lang/ClassLoader;)Landroid/os/Parcelable;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Llcz;

    .line 32
    .line 33
    iget-object p0, p0, Llcz;->a:Lsgp;

    .line 34
    .line 35
    :goto_0
    return-object p0

    .line 36
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 37
    .line 38
    const-string v0, "Type "

    .line 39
    .line 40
    const-string v1, " cannot be read from Parcel"

    .line 41
    .line 42
    invoke-static {p1, v0, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p1

    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0
.end method

.method public static synthetic K(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Object;Llct;)V
    .locals 1

    .line 1
    iget-object p3, p3, Llct;->a:Ljava/lang/String;

    .line 2
    .line 3
    const-string v0, "java.lang.Void"

    .line 4
    .line 5
    invoke-virtual {v0, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    const-string v0, "com.google.android.libraries.inputmethod.usagestore.proto.UsageStoreProto.UsageStore"

    .line 12
    .line 13
    invoke-virtual {v0, p3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    check-cast p2, Lsgp;

    .line 20
    .line 21
    new-instance p3, Llcz;

    .line 22
    .line 23
    invoke-direct {p3, p2}, Llcz;-><init>(Lsgp;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, p1, p3}, Landroid/os/Bundle;->putParcelable(Ljava/lang/String;Landroid/os/Parcelable;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void

    .line 30
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 31
    .line 32
    const-string p1, "Type "

    .line 33
    .line 34
    const-string p2, " cannot be written to Bundle"

    .line 35
    .line 36
    invoke-static {p3, p1, p2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw p0
.end method

.method public static synthetic L(Landroid/os/Parcel;Ljava/lang/Object;Llct;I)V
    .locals 1

    .line 1
    iget-object p2, p2, Llct;->a:Ljava/lang/String;

    .line 2
    .line 3
    const-string v0, "java.lang.Void"

    .line 4
    .line 5
    invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    const-string v0, "com.google.android.libraries.inputmethod.usagestore.proto.UsageStoreProto.UsageStore"

    .line 12
    .line 13
    invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    check-cast p1, Lsgp;

    .line 20
    .line 21
    new-instance p2, Llcz;

    .line 22
    .line 23
    invoke-direct {p2, p1}, Llcz;-><init>(Lsgp;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, p2, p3}, Landroid/os/Parcel;->writeParcelable(Landroid/os/Parcelable;I)V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void

    .line 30
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 31
    .line 32
    const-string p1, "Type "

    .line 33
    .line 34
    const-string p3, " cannot be written to Parcel"

    .line 35
    .line 36
    invoke-static {p2, p1, p3}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    throw p0
.end method

.method public static M(Lsew;Z)V
    .locals 3

    .line 1
    invoke-static {}, Lqev;->V()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sget-object v1, Lsex;->a:Ljava/util/EnumSet;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    invoke-virtual {v1, p0}, Ljava/util/EnumSet;->contains(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    invoke-virtual {v1, p0}, Ljava/util/EnumSet;->remove(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    sget-object p1, Lsex;->b:Ljava/util/EnumSet;

    .line 20
    .line 21
    invoke-virtual {p1, p0}, Ljava/util/EnumSet;->add(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    :cond_0
    invoke-virtual {v1}, Ljava/util/EnumSet;->isEmpty()Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    const/4 p1, 0x1

    .line 29
    if-eqz p0, :cond_1

    .line 30
    .line 31
    sget-object p0, Lsex;->b:Ljava/util/EnumSet;

    .line 32
    .line 33
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    xor-int/2addr p1, v2

    .line 38
    invoke-virtual {p0}, Ljava/util/EnumSet;->clear()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 39
    .line 40
    .line 41
    :cond_1
    monitor-exit v1

    .line 42
    invoke-static {}, Lqev;->V()Z

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    if-eq v0, p0, :cond_2

    .line 47
    .line 48
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    new-instance v0, Lsex;

    .line 53
    .line 54
    const/4 v1, 0x0

    .line 55
    invoke-direct {v0, v1, p1}, Lsex;-><init>(ZZ)V

    .line 56
    .line 57
    .line 58
    const-string p1, "UndoSuspendNotification$Companion.resume->NotificationCenter.notify"

    .line 59
    .line 60
    invoke-static {p1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    :try_start_1
    invoke-virtual {p0, v0}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 64
    .line 65
    .line 66
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :catchall_0
    move-exception p0

    .line 71
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 72
    .line 73
    .line 74
    throw p0

    .line 75
    :cond_2
    :goto_0
    return-void

    .line 76
    :catchall_1
    move-exception p0

    .line 77
    monitor-exit v1

    .line 78
    throw p0
.end method

.method public static N(Lsew;)V
    .locals 3

    .line 1
    invoke-static {}, Lqev;->V()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sget-object v1, Lsex;->a:Ljava/util/EnumSet;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    invoke-virtual {v1}, Ljava/util/EnumSet;->isEmpty()Z

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    sget-object v2, Lsex;->b:Ljava/util/EnumSet;

    .line 15
    .line 16
    invoke-virtual {v2}, Ljava/util/EnumSet;->clear()V

    .line 17
    .line 18
    .line 19
    :cond_0
    invoke-virtual {v1, p0}, Ljava/util/EnumSet;->contains(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    if-nez v2, :cond_1

    .line 24
    .line 25
    invoke-virtual {v1, p0}, Ljava/util/EnumSet;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 26
    .line 27
    .line 28
    :cond_1
    monitor-exit v1

    .line 29
    invoke-static {}, Lqev;->V()Z

    .line 30
    .line 31
    .line 32
    move-result p0

    .line 33
    if-eq v0, p0, :cond_2

    .line 34
    .line 35
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    new-instance v1, Lsex;

    .line 40
    .line 41
    const/4 v2, 0x1

    .line 42
    invoke-direct {v1, p0, v2}, Lsex;-><init>(ZZ)V

    .line 43
    .line 44
    .line 45
    const-string p0, "UndoSuspendNotification$Companion.suspend->NotificationCenter.notify"

    .line 46
    .line 47
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    :try_start_1
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 51
    .line 52
    .line 53
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :catchall_0
    move-exception p0

    .line 58
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 59
    .line 60
    .line 61
    throw p0

    .line 62
    :cond_2
    :goto_0
    return-void

    .line 63
    :catchall_1
    move-exception p0

    .line 64
    monitor-exit v1

    .line 65
    throw p0
.end method

.method public static O()Lsei;
    .locals 2

    .line 1
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-class v1, Lsek;

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lsek;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object v0, v0, Lsek;->a:Lsei;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 v0, 0x0

    .line 19
    :goto_0
    return-object v0
.end method

.method public static P(Lsei;)V
    .locals 2

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "undoRange"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    new-instance v1, Lsek;

    .line 13
    .line 14
    invoke-direct {v1, p0}, Lsek;-><init>(Lsei;)V

    .line 15
    .line 16
    .line 17
    const-string p0, "UndoRangeNotification$Companion.notify->NotificationCenter.notify"

    .line 18
    .line 19
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    :try_start_0
    invoke-virtual {v0, v1}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    .line 24
    .line 25
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :catchall_0
    move-exception p0

    .line 30
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 31
    .line 32
    .line 33
    throw p0
.end method

.method public static Q(Ljava/lang/String;II)Lsec;
    .locals 3

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "<this>"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-ltz p1, :cond_1

    .line 9
    .line 10
    if-gt p1, p2, :cond_1

    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-gt p2, v0, :cond_1

    .line 17
    .line 18
    new-instance v0, Lsec;

    .line 19
    .line 20
    invoke-direct {v0, p0, p1, p2}, Lsec;-><init>(Ljava/lang/String;II)V

    .line 21
    .line 22
    .line 23
    return-object v0

    .line 24
    :cond_1
    new-instance v0, Ljava/lang/StringIndexOutOfBoundsException;

    .line 25
    .line 26
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    new-instance v1, Ljava/lang/StringBuilder;

    .line 31
    .line 32
    const-string v2, "startIndex:"

    .line 33
    .line 34
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    const-string p1, ", endIndex:"

    .line 41
    .line 42
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    const-string p1, ", length:"

    .line 49
    .line 50
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-direct {v0, p0}, Ljava/lang/StringIndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    throw v0
.end method

.method public static S(Ljava/lang/String;IIZ)Lsdz;
    .locals 6

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "text"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    if-ltz p1, :cond_1

    .line 9
    .line 10
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-gt p1, v0, :cond_1

    .line 15
    .line 16
    if-gez p2, :cond_2

    .line 17
    .line 18
    :cond_1
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 19
    .line 20
    .line 21
    move-result v0

    .line 22
    new-instance v1, Ljava/lang/StringBuilder;

    .line 23
    .line 24
    const-string v2, "Invalid parameter detected: len:"

    .line 25
    .line 26
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    const-string v0, ", pos:"

    .line 33
    .line 34
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    const-string v0, ", offset:"

    .line 41
    .line 42
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {v1, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    sget-boolean v1, Lskm;->b:Z

    .line 53
    .line 54
    if-nez v1, :cond_6

    .line 55
    .line 56
    sget-object v1, Lsdz;->a:Lxhg;

    .line 57
    .line 58
    sget-object v2, Lood;->a:Lood;

    .line 59
    .line 60
    invoke-virtual {v1, v2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    const/16 v2, 0x1fa

    .line 65
    .line 66
    const-string v3, "Content.kt"

    .line 67
    .line 68
    const-string v4, "com/google/android/libraries/inputmethod/undo/Content$Companion"

    .line 69
    .line 70
    const-string v5, "create"

    .line 71
    .line 72
    invoke-interface {v1, v4, v5, v2, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    check-cast v1, Lxhd;

    .line 77
    .line 78
    const-string v2, "%s"

    .line 79
    .line 80
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    :cond_2
    new-instance v0, Lsdz;

    .line 84
    .line 85
    new-instance v1, Laczp;

    .line 86
    .line 87
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    const/4 v3, 0x0

    .line 92
    invoke-direct {v1, v3, v2}, Laczp;-><init>(II)V

    .line 93
    .line 94
    .line 95
    invoke-static {p1, v1}, Lacyo;->t(ILaczm;)I

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    if-gez p2, :cond_3

    .line 100
    .line 101
    move p2, v3

    .line 102
    :cond_3
    if-eqz p3, :cond_5

    .line 103
    .line 104
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 105
    .line 106
    .line 107
    move-result p3

    .line 108
    const/4 v2, 0x1

    .line 109
    if-ne p1, p3, :cond_4

    .line 110
    .line 111
    sget-object p1, Lpdp;->a:Lqpc;

    .line 112
    .line 113
    invoke-static {p1}, Lqpg;->f(Lqpc;)Z

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    if-nez p1, :cond_5

    .line 118
    .line 119
    :cond_4
    move v3, v2

    .line 120
    :cond_5
    invoke-direct {v0, p0, v1, p2, v3}, Lsdz;-><init>(Ljava/lang/String;IIZ)V

    .line 121
    .line 122
    .line 123
    return-object v0

    .line 124
    :cond_6
    new-instance p0, Ljava/lang/StringIndexOutOfBoundsException;

    .line 125
    .line 126
    invoke-direct {p0, v0}, Ljava/lang/StringIndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    throw p0
.end method

.method private static T(Ljava/lang/StringBuilder;JLjava/lang/String;Z)Z
    .locals 1

    .line 1
    sget-object v0, Lqgd;->d:Lbah;

    .line 2
    .line 3
    invoke-virtual {v0, p1, p2}, Lbah;->d(J)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Ljava/lang/String;

    .line 8
    .line 9
    if-eqz p1, :cond_1

    .line 10
    .line 11
    if-nez p4, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 14
    .line 15
    .line 16
    :cond_0
    invoke-virtual {p0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 17
    .line 18
    .line 19
    const/4 p4, 0x0

    .line 20
    :cond_1
    return p4
.end method

.method private static U(Lsgo;Lj$/time/Instant;I)I
    .locals 4

    .line 1
    iget-object v0, p0, Lsgo;->g:Laazg;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Laazg;->a:Laazg;

    .line 6
    .line 7
    :cond_0
    const-string v1, "getLastUsageTimestamp(...)"

    .line 8
    .line 9
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    invoke-static {v0}, Laats;->e(Laazg;)Lj$/time/Instant;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-static {v0}, Lnrp;->R(Lj$/time/Instant;)J

    .line 17
    .line 18
    .line 19
    move-result-wide v0

    .line 20
    invoke-static {p1}, Lnrp;->R(Lj$/time/Instant;)J

    .line 21
    .line 22
    .line 23
    move-result-wide v2

    .line 24
    iget-object p0, p0, Lsgo;->i:Laaxl;

    .line 25
    .line 26
    const-string p1, "getDailyCountersList(...)"

    .line 27
    .line 28
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    sub-long/2addr v0, v2

    .line 32
    long-to-int p1, v0

    .line 33
    add-int/2addr p1, p2

    .line 34
    invoke-static {p0, p1}, Lzws;->aP(Ljava/util/List;I)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Ljava/lang/Integer;

    .line 39
    .line 40
    if-eqz p0, :cond_1

    .line 41
    .line 42
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    goto :goto_0

    .line 47
    :cond_1
    const/4 p0, 0x0

    .line 48
    :goto_0
    return p0
.end method

.method private static V()Z
    .locals 2

    .line 1
    sget-object v0, Lsex;->a:Ljava/util/EnumSet;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-interface {v0}, Ljava/util/Collection;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    xor-int/lit8 v1, v1, 0x1

    .line 9
    .line 10
    monitor-exit v0

    .line 11
    return v1

    .line 12
    :catchall_0
    move-exception v1

    .line 13
    monitor-exit v0

    .line 14
    throw v1
.end method

.method public static a([I)[I
    .locals 2

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    :goto_0
    array-length v1, p0

    .line 5
    if-ge v0, v1, :cond_1

    .line 6
    .line 7
    aget v1, p0, v0

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    return-object p0

    .line 12
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_1
    const/4 p0, 0x0

    .line 16
    return-object p0
.end method

.method public static b(Lskw;)Lxaf;
    .locals 5

    .line 1
    new-instance v0, Lsku;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Lsku;-><init>(Lskw;)V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lacvo;

    .line 7
    .line 8
    invoke-direct {v1}, Lacvo;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-interface {v1, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0}, Lsku;->h()V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Lsku;->a()Lskw;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    const-string v3, "build(...)"

    .line 22
    .line 23
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-interface {v1, v2}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    iget-object v2, p0, Lskw;->i:Ljava/lang/String;

    .line 30
    .line 31
    invoke-virtual {v0, v2}, Lsku;->j(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    const/4 v2, 0x0

    .line 35
    iput-object v2, v0, Lsku;->d:Ljava/lang/String;

    .line 36
    .line 37
    invoke-virtual {v0}, Lsku;->a()Lskw;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    invoke-static {v4, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    invoke-interface {v1, v4}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    invoke-virtual {v0, v2}, Lsku;->j(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    iget-object p0, p0, Lskw;->j:Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {v0, p0}, Lsku;->i(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {v0}, Lsku;->a()Lskw;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    invoke-static {p0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    invoke-interface {v1, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    invoke-virtual {v0, v2}, Lsku;->j(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    iput-object v2, v0, Lsku;->d:Ljava/lang/String;

    .line 69
    .line 70
    invoke-virtual {v0}, Lsku;->a()Lskw;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    invoke-static {p0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    invoke-interface {v1, p0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    invoke-virtual {v1}, Lacvo;->b()Ljava/util/Set;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    if-nez p0, :cond_0

    .line 85
    .line 86
    const-string v0, "<this>"

    .line 87
    .line 88
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    :cond_0
    invoke-static {p0}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    const-string v0, "copyOf(...)"

    .line 96
    .line 97
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    return-object p0
.end method

.method public static c(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;)Z
    .locals 0

    .line 1
    iget p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeListItem;->f:I

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-static {p0, p1}, Lomk;->o(Landroid/content/Context;I)Lomh;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x0

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x1

    .line 24
    :goto_0
    return p0
.end method

.method public static d(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)Lqer;
    .locals 3

    .line 1
    new-instance v0, Lqer;

    .line 2
    .line 3
    invoke-direct {v0}, Lqer;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Lqer;->l(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->d:Ljava/lang/String;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Lqer;->i(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->e:Ljava/lang/String;

    .line 17
    .line 18
    invoke-virtual {v0, v1}, Lqer;->k(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->g:I

    .line 22
    .line 23
    iput v1, v0, Lqer;->e:I

    .line 24
    .line 25
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->i:Ljava/lang/String;

    .line 26
    .line 27
    iput-object v1, v0, Lqer;->f:Ljava/lang/String;

    .line 28
    .line 29
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->j:Z

    .line 30
    .line 31
    iput-boolean v1, v0, Lqer;->g:Z

    .line 32
    .line 33
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->k:Z

    .line 34
    .line 35
    iput-boolean v1, v0, Lqer;->h:Z

    .line 36
    .line 37
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->l:Z

    .line 38
    .line 39
    iput-boolean v1, v0, Lqer;->i:Z

    .line 40
    .line 41
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->m:I

    .line 42
    .line 43
    iput v1, v0, Lqer;->j:I

    .line 44
    .line 45
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->n:I

    .line 46
    .line 47
    iput v1, v0, Lqer;->k:I

    .line 48
    .line 49
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->o:Ljava/lang/String;

    .line 50
    .line 51
    iput-object v1, v0, Lqer;->l:Ljava/lang/String;

    .line 52
    .line 53
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->p:Z

    .line 54
    .line 55
    iput-boolean v1, v0, Lqer;->m:Z

    .line 56
    .line 57
    iget-object v1, v0, Lqer;->y:Lqek;

    .line 58
    .line 59
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->q:Lqel;

    .line 60
    .line 61
    invoke-virtual {v1, v2}, Lqek;->c(Lqel;)V

    .line 62
    .line 63
    .line 64
    iget-object v1, v0, Lqer;->z:Lqgo;

    .line 65
    .line 66
    iget-object v1, v1, Lqgo;->a:Ljava/util/List;

    .line 67
    .line 68
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 69
    .line 70
    .line 71
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->r:Lcom/google/android/libraries/inputmethod/metadata/ProcessorsDef;

    .line 72
    .line 73
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/metadata/ProcessorsDef;->b:[Ljava/lang/String;

    .line 74
    .line 75
    invoke-static {v1, v2}, Lzws;->aD(Ljava/util/Collection;[Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->s:I

    .line 79
    .line 80
    iput v1, v0, Lqer;->n:I

    .line 81
    .line 82
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->t:I

    .line 83
    .line 84
    iput v1, v0, Lqer;->o:I

    .line 85
    .line 86
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->u:Z

    .line 87
    .line 88
    iput-boolean v1, v0, Lqer;->p:Z

    .line 89
    .line 90
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->v:Z

    .line 91
    .line 92
    iput-boolean v1, v0, Lqer;->q:Z

    .line 93
    .line 94
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->w:Z

    .line 95
    .line 96
    iput-boolean v1, v0, Lqer;->r:Z

    .line 97
    .line 98
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 99
    .line 100
    invoke-virtual {v0, v1}, Lqer;->j(Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;)V

    .line 101
    .line 102
    .line 103
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->x:Lwze;

    .line 104
    .line 105
    if-nez v1, :cond_0

    .line 106
    .line 107
    const-string v2, "processedConditions"

    .line 108
    .line 109
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    :cond_0
    iget-object v2, v0, Lqer;->s:Ljava/util/Map;

    .line 113
    .line 114
    invoke-interface {v2}, Ljava/util/Map;->clear()V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v0, v1}, Lqer;->c(Ljava/util/Map;)V

    .line 118
    .line 119
    .line 120
    iget v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->y:I

    .line 121
    .line 122
    iput v1, v0, Lqer;->t:I

    .line 123
    .line 124
    iget-boolean v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->z:Z

    .line 125
    .line 126
    iput-boolean v1, v0, Lqer;->v:Z

    .line 127
    .line 128
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->A:Lskw;

    .line 129
    .line 130
    if-eqz v1, :cond_1

    .line 131
    .line 132
    iget-object v1, v1, Lskw;->n:Ljava/lang/String;

    .line 133
    .line 134
    goto :goto_0

    .line 135
    :cond_1
    const/4 v1, 0x0

    .line 136
    :goto_0
    iput-object v1, v0, Lqer;->w:Ljava/lang/String;

    .line 137
    .line 138
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->B:Z

    .line 139
    .line 140
    iput-boolean p0, v0, Lqer;->x:Z

    .line 141
    .line 142
    return-object v0
.end method

.method public static e(Lqga;)Ljava/lang/Object;
    .locals 1

    .line 1
    instance-of v0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;

    .line 6
    .line 7
    iget p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardSource$Xml;->a:I

    .line 8
    .line 9
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-interface {p0}, Lqga;->a()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    :goto_0
    return-object p0
.end method

.method public static f(Landroid/os/Parcel;Lslf;)Lqfm;
    .locals 5

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "source"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Landroid/os/Parcel;->readInt()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    const/4 v1, 0x0

    .line 13
    if-eqz v0, :cond_b

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    if-eq v0, v2, :cond_a

    .line 17
    .line 18
    const/4 v2, 0x2

    .line 19
    if-eq v0, v2, :cond_7

    .line 20
    .line 21
    const/4 v2, 0x3

    .line 22
    if-eq v0, v2, :cond_3

    .line 23
    .line 24
    const/4 v1, 0x4

    .line 25
    if-ne v0, v1, :cond_2

    .line 26
    .line 27
    invoke-virtual {p1, p0}, Lslf;->a(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    if-eqz p0, :cond_1

    .line 32
    .line 33
    check-cast p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 34
    .line 35
    new-instance v1, Lqfj;

    .line 36
    .line 37
    invoke-direct {v1, p0}, Lqfj;-><init>(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 42
    .line 43
    const-string p1, "KeyFragment cannot be null for TYPE_DYNAMIC_MERGE_KEY"

    .line 44
    .line 45
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0

    .line 49
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 50
    .line 51
    const-string p1, "Unknown KeyMappingRule type: "

    .line 52
    .line 53
    invoke-static {v0, p1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    throw p0

    .line 61
    :cond_3
    iget-object v0, p1, Lslf;->b:[Ljava/lang/Object;

    .line 62
    .line 63
    const/4 v2, 0x0

    .line 64
    if-eqz v0, :cond_5

    .line 65
    .line 66
    invoke-virtual {p0}, Landroid/os/Parcel;->readInt()I

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    const/4 v3, -0x1

    .line 71
    if-eq v0, v3, :cond_5

    .line 72
    .line 73
    iget-object v1, p1, Lslf;->a:Landroid/os/Parcelable$Creator;

    .line 74
    .line 75
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    check-cast v1, Landroid/os/Parcelable$Creator;

    .line 80
    .line 81
    invoke-interface {v1, v0}, Landroid/os/Parcelable$Creator;->newArray(I)[Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    move v3, v2

    .line 86
    :goto_0
    if-ge v3, v0, :cond_5

    .line 87
    .line 88
    invoke-virtual {p1, p0}, Lslf;->a(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v4

    .line 92
    if-eqz v4, :cond_4

    .line 93
    .line 94
    aput-object v4, v1, v3

    .line 95
    .line 96
    :cond_4
    add-int/lit8 v3, v3, 0x1

    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_5
    check-cast v1, [Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 100
    .line 101
    if-nez v1, :cond_6

    .line 102
    .line 103
    new-array v1, v2, [Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 104
    .line 105
    :cond_6
    new-instance p0, Lqfk;

    .line 106
    .line 107
    invoke-direct {p0, v1}, Lqfk;-><init>(Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    move-object v1, p0

    .line 111
    goto :goto_1

    .line 112
    :cond_7
    invoke-virtual {p1, p0}, Lslf;->a(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    if-eqz p1, :cond_9

    .line 117
    .line 118
    check-cast p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 119
    .line 120
    invoke-virtual {p0}, Landroid/os/Parcel;->createLongArray()[J

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    if-eqz p0, :cond_8

    .line 125
    .line 126
    new-instance v1, Lqfl;

    .line 127
    .line 128
    invoke-direct {v1, p1, p0}, Lqfl;-><init>(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;[J)V

    .line 129
    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_8
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 133
    .line 134
    const-string p1, "StatesToExclude array cannot be null for TYPE_MERGE_KEY"

    .line 135
    .line 136
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    throw p0

    .line 140
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 141
    .line 142
    const-string p1, "KeyFragment cannot be null for TYPE_MERGE_KEY"

    .line 143
    .line 144
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    throw p0

    .line 148
    :cond_a
    invoke-virtual {p1, p0}, Lslf;->a(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    check-cast p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 153
    .line 154
    new-instance v1, Lqfk;

    .line 155
    .line 156
    invoke-direct {v1, p0}, Lqfk;-><init>(Ljava/lang/Object;)V

    .line 157
    .line 158
    .line 159
    :cond_b
    :goto_1
    return-object v1
.end method

.method public static g(Landroid/os/Parcel;Lqfm;Lslf;)V
    .locals 3

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string v0, "dest"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    if-nez p1, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Landroid/os/Parcel;->writeInt(I)V

    .line 12
    .line 13
    .line 14
    goto :goto_1

    .line 15
    :cond_1
    instance-of v1, p1, Lqfk;

    .line 16
    .line 17
    if-eqz v1, :cond_5

    .line 18
    .line 19
    check-cast p1, Lqfk;

    .line 20
    .line 21
    iget-object p1, p1, Lqfk;->a:Ljava/lang/Object;

    .line 22
    .line 23
    const/4 v1, 0x1

    .line 24
    if-nez p1, :cond_2

    .line 25
    .line 26
    invoke-virtual {p0, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 27
    .line 28
    .line 29
    const/4 p1, 0x0

    .line 30
    invoke-virtual {p2, p0, p1}, Lslf;->d(Landroid/os/Parcel;Ljava/lang/Object;)V

    .line 31
    .line 32
    .line 33
    goto :goto_1

    .line 34
    :cond_2
    instance-of v2, p1, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 35
    .line 36
    if-eqz v2, :cond_3

    .line 37
    .line 38
    invoke-virtual {p0, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p2, p0, p1}, Lslf;->d(Landroid/os/Parcel;Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_3
    instance-of v1, p1, [Ljava/lang/Object;

    .line 46
    .line 47
    if-eqz v1, :cond_4

    .line 48
    .line 49
    const/4 v1, 0x3

    .line 50
    invoke-virtual {p0, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 51
    .line 52
    .line 53
    check-cast p1, [Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 54
    .line 55
    array-length v1, p1

    .line 56
    invoke-virtual {p0, v1}, Landroid/os/Parcel;->writeInt(I)V

    .line 57
    .line 58
    .line 59
    :goto_0
    if-ge v0, v1, :cond_7

    .line 60
    .line 61
    aget-object v2, p1, v0

    .line 62
    .line 63
    invoke-virtual {p2, p0, v2}, Lslf;->d(Landroid/os/Parcel;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    add-int/lit8 v0, v0, 0x1

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_4
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 74
    .line 75
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    const-string p2, "Unsupported key type: "

    .line 83
    .line 84
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    throw p1

    .line 92
    :cond_5
    instance-of v0, p1, Lqfl;

    .line 93
    .line 94
    if-eqz v0, :cond_6

    .line 95
    .line 96
    const/4 v0, 0x2

    .line 97
    invoke-virtual {p0, v0}, Landroid/os/Parcel;->writeInt(I)V

    .line 98
    .line 99
    .line 100
    check-cast p1, Lqfl;

    .line 101
    .line 102
    iget-object v0, p1, Lqfl;->a:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 103
    .line 104
    invoke-virtual {p2, p0, v0}, Lslf;->d(Landroid/os/Parcel;Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    iget-object p1, p1, Lqfl;->b:[J

    .line 108
    .line 109
    invoke-virtual {p0, p1}, Landroid/os/Parcel;->writeLongArray([J)V

    .line 110
    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_6
    instance-of v0, p1, Lqfj;

    .line 114
    .line 115
    if-eqz v0, :cond_8

    .line 116
    .line 117
    const/4 v0, 0x4

    .line 118
    invoke-virtual {p0, v0}, Landroid/os/Parcel;->writeInt(I)V

    .line 119
    .line 120
    .line 121
    check-cast p1, Lqfj;

    .line 122
    .line 123
    iget-object p1, p1, Lqfj;->a:Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 124
    .line 125
    invoke-virtual {p2, p0, p1}, Lslf;->d(Landroid/os/Parcel;Ljava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    :cond_7
    :goto_1
    return-void

    .line 129
    :cond_8
    new-instance p0, Lacti;

    .line 130
    .line 131
    invoke-direct {p0}, Lacti;-><init>()V

    .line 132
    .line 133
    .line 134
    throw p0
.end method

.method public static h(Landroid/util/SparseArray;)J
    .locals 6

    .line 1
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    const-wide/16 v2, 0x0

    .line 7
    .line 8
    :goto_0
    if-ge v1, v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0, v1}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v4

    .line 14
    check-cast v4, Lqhc;

    .line 15
    .line 16
    iget-wide v4, v4, Lqhc;->c:J

    .line 17
    .line 18
    or-long/2addr v2, v4

    .line 19
    add-int/lit8 v1, v1, 0x1

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    return-wide v2
.end method

.method public static i(J[J)Z
    .locals 7

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "statesToExclude"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    array-length v0, p2

    .line 9
    const/4 v1, 0x0

    .line 10
    move v2, v1

    .line 11
    :goto_0
    if-ge v2, v0, :cond_2

    .line 12
    .line 13
    aget-wide v3, p2, v2

    .line 14
    .line 15
    and-long v5, p0, v3

    .line 16
    .line 17
    cmp-long v3, v5, v3

    .line 18
    .line 19
    if-nez v3, :cond_1

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    goto :goto_1

    .line 23
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_2
    :goto_1
    return v1
.end method

.method public static j(Landroid/util/SparseArray;Landroid/util/SparseArray;)Z
    .locals 6

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    invoke-virtual {p1}, Landroid/util/SparseArray;->size()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    const/4 v3, 0x0

    .line 13
    if-ne v1, v2, :cond_0

    .line 14
    .line 15
    move v2, v3

    .line 16
    :goto_0
    if-ge v2, v1, :cond_1

    .line 17
    .line 18
    invoke-virtual {p0, v2}, Landroid/util/SparseArray;->keyAt(I)I

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    invoke-virtual {p1, v2}, Landroid/util/SparseArray;->keyAt(I)I

    .line 23
    .line 24
    .line 25
    move-result v5

    .line 26
    if-ne v4, v5, :cond_0

    .line 27
    .line 28
    invoke-virtual {p0, v2}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    invoke-virtual {p1, v2}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v5

    .line 36
    invoke-static {v4, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    if-eqz v4, :cond_0

    .line 41
    .line 42
    add-int/lit8 v2, v2, 0x1

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    move v0, v3

    .line 46
    :cond_1
    return v0
.end method

.method public static k(Landroid/util/SparseArray;)I
    .locals 5

    .line 1
    invoke-virtual {p0}, Landroid/util/SparseArray;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x1

    .line 7
    move v3, v1

    .line 8
    :goto_0
    if-ge v3, v0, :cond_1

    .line 9
    .line 10
    mul-int/lit8 v2, v2, 0x1f

    .line 11
    .line 12
    invoke-virtual {p0, v3}, Landroid/util/SparseArray;->keyAt(I)I

    .line 13
    .line 14
    .line 15
    move-result v4

    .line 16
    add-int/2addr v2, v4

    .line 17
    invoke-virtual {p0, v3}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    if-eqz v4, :cond_0

    .line 22
    .line 23
    invoke-virtual {v4}, Ljava/lang/Object;->hashCode()I

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    goto :goto_1

    .line 28
    :cond_0
    move v4, v1

    .line 29
    :goto_1
    mul-int/lit8 v2, v2, 0x1f

    .line 30
    .line 31
    add-int/2addr v2, v4

    .line 32
    add-int/lit8 v3, v3, 0x1

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    return v2
.end method

.method public static l(Landroid/util/AttributeSet;Ljava/lang/String;[J)[J
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-interface {p0, v0, p1}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    sget-object p1, Lqgd;->a:Lxhg;

    .line 7
    .line 8
    sget-object p1, Lqfe;->b:Lwsg;

    .line 9
    .line 10
    if-eqz p0, :cond_3

    .line 11
    .line 12
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_3

    .line 17
    .line 18
    if-nez p1, :cond_0

    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    new-array p1, p1, [J

    .line 22
    .line 23
    const/4 v0, 0x0

    .line 24
    invoke-static {p0}, Lqev;->C(Ljava/lang/String;)J

    .line 25
    .line 26
    .line 27
    move-result-wide v1

    .line 28
    aput-wide v1, p1, v0

    .line 29
    .line 30
    goto :goto_1

    .line 31
    :cond_0
    new-instance v0, Ljava/util/ArrayList;

    .line 32
    .line 33
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 34
    .line 35
    .line 36
    invoke-virtual {p1, p0}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 45
    .line 46
    .line 47
    move-result p1

    .line 48
    if-eqz p1, :cond_1

    .line 49
    .line 50
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    const-string v1, "next(...)"

    .line 55
    .line 56
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    check-cast p1, Ljava/lang/String;

    .line 60
    .line 61
    invoke-static {p1}, Lqev;->C(Ljava/lang/String;)J

    .line 62
    .line 63
    .line 64
    move-result-wide v1

    .line 65
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-virtual {v0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_1
    const-wide/16 p0, 0x0

    .line 74
    .line 75
    invoke-static {p0, p1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    invoke-static {v0, p0}, Lpjh;->aY(Ljava/util/ArrayList;Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 83
    .line 84
    .line 85
    move-result p0

    .line 86
    if-eqz p0, :cond_2

    .line 87
    .line 88
    sget-object p1, Lnih;->d:[J

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :cond_2
    invoke-static {v0}, Lxku;->az(Ljava/util/Collection;)[J

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    const-string p0, "toArray(...)"

    .line 96
    .line 97
    invoke-static {p1, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_3
    sget-object p1, Lnih;->d:[J

    .line 102
    .line 103
    :goto_1
    array-length p0, p1

    .line 104
    if-nez p0, :cond_4

    .line 105
    .line 106
    return-object p2

    .line 107
    :cond_4
    return-object p1
.end method

.method public static m(Landroid/content/Context;ILysr;)Lwyx;
    .locals 9

    .line 1
    const-string v0, "Failed to load ImeDefs from %s"

    .line 2
    .line 3
    const-string v1, "0"

    .line 4
    .line 5
    const-string v2, "#0x"

    .line 6
    .line 7
    const-string v3, "loadImeDefs"

    .line 8
    .line 9
    const-string v4, "com/google/android/libraries/inputmethod/metadata/ImeDef$Companion"

    .line 10
    .line 11
    const-string v5, "ImeDef.kt"

    .line 12
    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    const-string v6, "context"

    .line 16
    .line 17
    invoke-static {v6}, Lacyo;->i(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    new-instance v6, Lwys;

    .line 21
    .line 22
    const/4 v7, 0x4

    .line 23
    invoke-direct {v6, v7}, Lwym;-><init>(I)V

    .line 24
    .line 25
    .line 26
    new-instance v7, Lqer;

    .line 27
    .line 28
    invoke-direct {v7}, Lqer;-><init>()V

    .line 29
    .line 30
    .line 31
    :try_start_0
    new-instance v8, Lqes;

    .line 32
    .line 33
    invoke-direct {v8, v7, v6}, Lqes;-><init>(Lqer;Lwys;)V

    .line 34
    .line 35
    .line 36
    invoke-static {p0, p1, p2, v8}, Ltux;->i(Landroid/content/Context;ILysr;Ltuw;)V
    :try_end_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :catch_0
    move-exception p0

    .line 41
    sget-object p2, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a:Lxhg;

    .line 42
    .line 43
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    check-cast p2, Lxhd;

    .line 48
    .line 49
    invoke-interface {p2, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    const/16 p2, 0x438

    .line 54
    .line 55
    invoke-interface {p0, v4, v3, p2, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    check-cast p0, Lxhd;

    .line 60
    .line 61
    sget-object p2, Lslj;->a:Ljava/util/Map;

    .line 62
    .line 63
    if-eqz p1, :cond_1

    .line 64
    .line 65
    invoke-static {p1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    invoke-virtual {v2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v1

    .line 77
    :cond_1
    invoke-interface {p0, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :catch_1
    move-exception p0

    .line 82
    sget-object p2, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->a:Lxhg;

    .line 83
    .line 84
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 85
    .line 86
    .line 87
    move-result-object p2

    .line 88
    check-cast p2, Lxhd;

    .line 89
    .line 90
    invoke-interface {p2, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    const/16 p2, 0x430

    .line 95
    .line 96
    invoke-interface {p0, v4, v3, p2, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Lxhd;

    .line 101
    .line 102
    sget-object p2, Lslj;->a:Ljava/util/Map;

    .line 103
    .line 104
    if-eqz p1, :cond_2

    .line 105
    .line 106
    invoke-static {p1}, Ljava/lang/Integer;->toHexString(I)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    invoke-virtual {v2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    :cond_2
    invoke-interface {p0, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    :goto_0
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    const-string p1, "build(...)"

    .line 126
    .line 127
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 128
    .line 129
    .line 130
    return-object p0
.end method

.method public static n(Landroid/os/Parcel;)[I
    .locals 4

    .line 1
    invoke-virtual {p0}, Landroid/os/Parcel;->readInt()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-gtz v0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lnih;->b:[I

    .line 8
    .line 9
    return-object p0

    .line 10
    :cond_0
    new-array v1, v0, [I

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    :goto_0
    if-ge v2, v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {p0}, Landroid/os/Parcel;->readInt()I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    aput v3, v1, v2

    .line 20
    .line 21
    add-int/lit8 v2, v2, 0x1

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    return-object v1
.end method

.method public static o(Ltux;Landroid/util/AttributeSet;)Ljava/lang/String;
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    const-string v1, "name"

    .line 3
    .line 4
    invoke-interface {p1, v0, v1}, Landroid/util/AttributeSet;->getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-nez v0, :cond_1

    .line 13
    .line 14
    if-nez p1, :cond_0

    .line 15
    .line 16
    invoke-static {}, Lacyo;->g()V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-object p1

    .line 20
    :cond_1
    invoke-virtual {p0}, Ltux;->c()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    const-string v0, "Condition matcher name unspecified in node "

    .line 29
    .line 30
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    const/4 v0, 0x0

    .line 35
    new-array v0, v0, [Ljava/lang/Object;

    .line 36
    .line 37
    invoke-virtual {p0, p1, v0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    throw p0
.end method

.method public static p(Ljava/lang/String;)Lqge;
    .locals 5

    .line 1
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lqge;->a:Lxhg;

    .line 8
    .line 9
    sget-object v1, Lood;->a:Lood;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/16 v1, 0x59

    .line 16
    .line 17
    const-string v2, "KeyboardType.kt"

    .line 18
    .line 19
    const-string v3, "com/google/android/libraries/inputmethod/metadata/KeyboardType$Companion"

    .line 20
    .line 21
    const-string v4, "get"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    const-string v1, "name should not be empty"

    .line 30
    .line 31
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    :cond_0
    if-nez p0, :cond_1

    .line 35
    .line 36
    const-string p0, ""

    .line 37
    .line 38
    :cond_1
    const/16 v0, 0x5a

    .line 39
    .line 40
    const/16 v1, 0x20

    .line 41
    .line 42
    const/16 v2, 0x41

    .line 43
    .line 44
    invoke-static {p0, v2, v0, v1}, Lslv;->l(Ljava/lang/String;CCI)[C

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    if-eqz v0, :cond_2

    .line 49
    .line 50
    new-instance p0, Ljava/lang/String;

    .line 51
    .line 52
    invoke-direct {p0, v0}, Ljava/lang/String;-><init>([C)V

    .line 53
    .line 54
    .line 55
    :cond_2
    sget-object v0, Lqge;->l:Lj$/util/concurrent/ConcurrentHashMap;

    .line 56
    .line 57
    invoke-virtual {v0, p0}, Lj$/util/concurrent/ConcurrentHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v1

    .line 61
    check-cast v1, Lqge;

    .line 62
    .line 63
    if-nez v1, :cond_3

    .line 64
    .line 65
    new-instance v1, Lqge;

    .line 66
    .line 67
    invoke-direct {v1, p0}, Lqge;-><init>(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0, p0, v1}, Lj$/util/concurrent/ConcurrentHashMap;->putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Lqge;

    .line 75
    .line 76
    if-eqz p0, :cond_3

    .line 77
    .line 78
    move-object v1, p0

    .line 79
    :cond_3
    return-object v1
.end method

.method public static q(Ljava/lang/Object;)Lqge;
    .locals 1

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    instance-of v0, p0, Lqge;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lqge;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    instance-of v0, p0, Ljava/lang/String;

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    move-object v0, p0

    .line 15
    check-cast v0, Ljava/lang/CharSequence;

    .line 16
    .line 17
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-nez v0, :cond_1

    .line 22
    .line 23
    check-cast p0, Ljava/lang/String;

    .line 24
    .line 25
    invoke-static {p0}, Lqev;->p(Ljava/lang/String;)Lqge;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_0

    .line 30
    :cond_1
    const/4 p0, 0x0

    .line 31
    :goto_0
    return-object p0
.end method

.method public static r(J)I
    .locals 5

    .line 1
    const-wide v0, 0x60000000000L

    .line 2
    .line 3
    .line 4
    .line 5
    .line 6
    and-long v2, p0, v0

    .line 7
    .line 8
    cmp-long v0, v2, v0

    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    const/high16 v0, 0x100000

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    :goto_0
    const-wide/16 v1, 0x1

    .line 17
    .line 18
    and-long v3, p0, v1

    .line 19
    .line 20
    cmp-long v1, v3, v1

    .line 21
    .line 22
    if-nez v1, :cond_1

    .line 23
    .line 24
    or-int/lit8 v0, v0, 0x1

    .line 25
    .line 26
    :cond_1
    const-wide/16 v1, 0x4

    .line 27
    .line 28
    and-long v3, p0, v1

    .line 29
    .line 30
    cmp-long v1, v3, v1

    .line 31
    .line 32
    if-nez v1, :cond_2

    .line 33
    .line 34
    or-int/lit8 v0, v0, 0x12

    .line 35
    .line 36
    :cond_2
    const-wide v1, 0x100000000000L

    .line 37
    .line 38
    .line 39
    .line 40
    .line 41
    and-long v3, p0, v1

    .line 42
    .line 43
    cmp-long v1, v3, v1

    .line 44
    .line 45
    if-nez v1, :cond_3

    .line 46
    .line 47
    or-int/lit8 v0, v0, 0x22

    .line 48
    .line 49
    :cond_3
    const-wide/16 v1, 0x8

    .line 50
    .line 51
    and-long v3, p0, v1

    .line 52
    .line 53
    cmp-long v1, v3, v1

    .line 54
    .line 55
    if-nez v1, :cond_4

    .line 56
    .line 57
    or-int/lit16 v0, v0, 0x1000

    .line 58
    .line 59
    :cond_4
    const-wide/16 v1, 0x10

    .line 60
    .line 61
    and-long/2addr p0, v1

    .line 62
    cmp-long p0, p0, v1

    .line 63
    .line 64
    if-nez p0, :cond_5

    .line 65
    .line 66
    const/high16 p0, 0x10000

    .line 67
    .line 68
    or-int/2addr v0, p0

    .line 69
    :cond_5
    return v0
.end method

.method public static s(JJ)I
    .locals 4

    .line 1
    xor-long/2addr p0, p2

    .line 2
    const-wide v0, 0x60000000000L

    .line 3
    .line 4
    .line 5
    .line 6
    .line 7
    and-long v2, p0, v0

    .line 8
    .line 9
    cmp-long v2, v2, v0

    .line 10
    .line 11
    if-nez v2, :cond_1

    .line 12
    .line 13
    and-long/2addr p2, v0

    .line 14
    cmp-long p0, p2, v0

    .line 15
    .line 16
    if-nez p0, :cond_0

    .line 17
    .line 18
    const p0, 0x7f14015a

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const p0, 0x7f140158

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    const-wide/16 v0, 0x42

    .line 27
    .line 28
    and-long/2addr p0, v0

    .line 29
    const-wide/16 v0, 0x0

    .line 30
    .line 31
    cmp-long p0, p0, v0

    .line 32
    .line 33
    if-eqz p0, :cond_3

    .line 34
    .line 35
    const-wide/16 p0, 0x1

    .line 36
    .line 37
    and-long v0, p2, p0

    .line 38
    .line 39
    cmp-long p0, v0, p0

    .line 40
    .line 41
    if-eqz p0, :cond_2

    .line 42
    .line 43
    if-eqz p0, :cond_3

    .line 44
    .line 45
    invoke-static {p2, p3}, Lqev;->u(J)Z

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    if-nez p0, :cond_3

    .line 50
    .line 51
    const p0, 0x7f140ceb

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    const p0, 0x7f140ced

    .line 56
    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_3
    const/4 p0, 0x0

    .line 60
    :goto_0
    return p0
.end method

.method public static t(J)J
    .locals 2

    .line 1
    sget-wide v0, Lqgd;->N:J

    .line 2
    .line 3
    and-long/2addr p0, v0

    .line 4
    return-wide p0
.end method

.method public static u(J)Z
    .locals 2

    .line 1
    const-wide v0, 0x60000000000L

    .line 2
    .line 3
    .line 4
    .line 5
    .line 6
    and-long/2addr p0, v0

    .line 7
    const-wide v0, 0x20000000000L

    .line 8
    .line 9
    .line 10
    .line 11
    .line 12
    cmp-long p0, p0, v0

    .line 13
    .line 14
    if-nez p0, :cond_0

    .line 15
    .line 16
    const/4 p0, 0x1

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x0

    .line 19
    :goto_0
    return p0
.end method

.method public static v(J)Z
    .locals 2

    .line 1
    const-wide v0, 0x60000000000L

    .line 2
    .line 3
    .line 4
    .line 5
    .line 6
    and-long/2addr p0, v0

    .line 7
    cmp-long p0, p0, v0

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public static w(J)Z
    .locals 2

    .line 1
    const-wide/16 v0, 0x100

    .line 2
    .line 3
    and-long/2addr p0, v0

    .line 4
    cmp-long p0, p0, v0

    .line 5
    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method

.method public static x(J)Z
    .locals 2

    .line 1
    const-wide v0, 0x2000000000L

    .line 2
    .line 3
    .line 4
    .line 5
    .line 6
    and-long/2addr p0, v0

    .line 7
    cmp-long p0, p0, v0

    .line 8
    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public static y(J)Z
    .locals 2

    .line 1
    const-wide/16 v0, 0x41

    .line 2
    .line 3
    and-long/2addr p0, v0

    .line 4
    cmp-long p0, p0, v0

    .line 5
    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method

.method public static z(J)Z
    .locals 2

    .line 1
    const-wide/16 v0, 0x3

    .line 2
    .line 3
    and-long/2addr p0, v0

    .line 4
    cmp-long p0, p0, v0

    .line 5
    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method


# virtual methods
.method public final R(Lpfx;Landroid/view/inputmethod/EditorInfo;)Lsdz;
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p2, :cond_0

    .line 3
    .line 4
    :try_start_0
    iget-object v1, p2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    move-object v1, v0

    .line 8
    :goto_0
    sget-object v2, Lodj;->c:Lodj;

    .line 9
    .line 10
    iget-object v2, v2, Lodj;->n:Ljava/lang/String;

    .line 11
    .line 12
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v2
    :try_end_0
    .catch Ljava/lang/StringIndexOutOfBoundsException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    const-string v3, ""

    .line 17
    .line 18
    if-eqz v2, :cond_9

    .line 19
    .line 20
    if-nez p2, :cond_1

    .line 21
    .line 22
    :try_start_1
    invoke-static {}, Lacyo;->g()V

    .line 23
    .line 24
    .line 25
    :cond_1
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    invoke-static {p2}, Lodi;->C(Landroid/view/inputmethod/EditorInfo;)Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-eqz v2, :cond_8

    .line 38
    .line 39
    invoke-static {p2}, Lodi;->L(Landroid/view/inputmethod/EditorInfo;)Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    if-eqz v2, :cond_8

    .line 44
    .line 45
    invoke-static {p2}, Lodi;->J(Landroid/view/inputmethod/EditorInfo;)Z

    .line 46
    .line 47
    .line 48
    move-result v2

    .line 49
    if-eqz v2, :cond_8

    .line 50
    .line 51
    iget v2, p2, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 52
    .line 53
    const/high16 v4, 0x10000

    .line 54
    .line 55
    and-int/2addr v2, v4

    .line 56
    if-nez v2, :cond_8

    .line 57
    .line 58
    iget-object p0, p1, Lpfx;->b:Lpgc;

    .line 59
    .line 60
    iget-object p0, p0, Lpgc;->i:Lpgb;

    .line 61
    .line 62
    sget-object v0, Lpgb;->f:Lpgb;

    .line 63
    .line 64
    const/4 v2, 0x1

    .line 65
    const/4 v4, 0x0

    .line 66
    if-ne p0, v0, :cond_2

    .line 67
    .line 68
    invoke-virtual {p1}, Lpfx;->c()I

    .line 69
    .line 70
    .line 71
    move-result v0

    .line 72
    if-nez v0, :cond_2

    .line 73
    .line 74
    const-string v0, "\n\n"

    .line 75
    .line 76
    invoke-static {v1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    if-eqz v0, :cond_2

    .line 81
    .line 82
    invoke-virtual {p1}, Lpfx;->d()I

    .line 83
    .line 84
    .line 85
    move-result v0

    .line 86
    if-eqz v0, :cond_3

    .line 87
    .line 88
    :cond_2
    sget-object v0, Lpgb;->b:Lpgb;

    .line 89
    .line 90
    if-ne p0, v0, :cond_4

    .line 91
    .line 92
    invoke-virtual {p1}, Lpfx;->c()I

    .line 93
    .line 94
    .line 95
    move-result p0

    .line 96
    if-nez p0, :cond_4

    .line 97
    .line 98
    const-string p0, "\n"

    .line 99
    .line 100
    invoke-static {v1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result p0

    .line 104
    if-eqz p0, :cond_4

    .line 105
    .line 106
    invoke-virtual {p1}, Lpfx;->d()I

    .line 107
    .line 108
    .line 109
    move-result p0

    .line 110
    if-nez p0, :cond_4

    .line 111
    .line 112
    :cond_3
    invoke-static {v3, v4, v2, v4}, Lqev;->S(Ljava/lang/String;IIZ)Lsdz;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    return-object p0

    .line 117
    :cond_4
    invoke-virtual {p1}, Lpfx;->c()I

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    const/16 v0, 0xa

    .line 122
    .line 123
    if-nez p0, :cond_5

    .line 124
    .line 125
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 126
    .line 127
    .line 128
    move-result p0

    .line 129
    if-lez p0, :cond_5

    .line 130
    .line 131
    invoke-virtual {p1}, Lpfx;->d()I

    .line 132
    .line 133
    .line 134
    move-result p0

    .line 135
    if-eqz p0, :cond_5

    .line 136
    .line 137
    invoke-virtual {v1, v4}, Ljava/lang/String;->charAt(I)C

    .line 138
    .line 139
    .line 140
    move-result p0

    .line 141
    if-eq p0, v0, :cond_6

    .line 142
    .line 143
    :cond_5
    move v2, v4

    .line 144
    :cond_6
    invoke-virtual {p1}, Lpfx;->o()Z

    .line 145
    .line 146
    .line 147
    move-result p0

    .line 148
    if-nez p0, :cond_7

    .line 149
    .line 150
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 151
    .line 152
    .line 153
    move-result p0

    .line 154
    sub-int/2addr p0, v2

    .line 155
    if-lez p0, :cond_7

    .line 156
    .line 157
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 158
    .line 159
    .line 160
    move-result p0

    .line 161
    add-int/lit8 p0, p0, -0x1

    .line 162
    .line 163
    invoke-virtual {v1, p0}, Ljava/lang/String;->charAt(I)C

    .line 164
    .line 165
    .line 166
    move-result p0

    .line 167
    if-ne p0, v0, :cond_7

    .line 168
    .line 169
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 170
    .line 171
    .line 172
    move-result p0

    .line 173
    add-int/lit8 p0, p0, -0x1

    .line 174
    .line 175
    goto :goto_1

    .line 176
    :cond_7
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 177
    .line 178
    .line 179
    move-result p0

    .line 180
    :goto_1
    invoke-virtual {v1, v2, p0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    const-string v0, "substring(...)"

    .line 185
    .line 186
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {p1}, Lpfx;->d()I

    .line 190
    .line 191
    .line 192
    move-result v0

    .line 193
    sub-int/2addr v0, v2

    .line 194
    new-instance v1, Laczp;

    .line 195
    .line 196
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 197
    .line 198
    .line 199
    move-result v3

    .line 200
    invoke-direct {v1, v4, v3}, Laczp;-><init>(II)V

    .line 201
    .line 202
    .line 203
    invoke-static {v0, v1}, Lacyo;->t(ILaczm;)I

    .line 204
    .line 205
    .line 206
    move-result v0

    .line 207
    invoke-virtual {p1}, Lpfx;->c()I

    .line 208
    .line 209
    .line 210
    move-result v1

    .line 211
    add-int/2addr v1, v2

    .line 212
    invoke-virtual {p1}, Lpfx;->o()Z

    .line 213
    .line 214
    .line 215
    move-result p1

    .line 216
    invoke-static {p0, v0, v1, p1}, Lqev;->S(Ljava/lang/String;IIZ)Lsdz;

    .line 217
    .line 218
    .line 219
    move-result-object p0

    .line 220
    return-object p0

    .line 221
    :cond_8
    invoke-virtual {p0, p1, v0}, Lqev;->R(Lpfx;Landroid/view/inputmethod/EditorInfo;)Lsdz;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    return-object p0

    .line 226
    :cond_9
    sget-object v2, Lodj;->e:Lodj;

    .line 227
    .line 228
    iget-object v2, v2, Lodj;->n:Ljava/lang/String;

    .line 229
    .line 230
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    move-result v1

    .line 234
    if-eqz v1, :cond_d

    .line 235
    .line 236
    if-nez p2, :cond_a

    .line 237
    .line 238
    invoke-static {}, Lacyo;->g()V

    .line 239
    .line 240
    .line 241
    :cond_a
    invoke-static {p2}, Lodi;->ab(Landroid/view/inputmethod/EditorInfo;)Z

    .line 242
    .line 243
    .line 244
    move-result v1

    .line 245
    if-eqz v1, :cond_c

    .line 246
    .line 247
    invoke-static {p2}, Lodi;->J(Landroid/view/inputmethod/EditorInfo;)Z

    .line 248
    .line 249
    .line 250
    move-result v1

    .line 251
    if-eqz v1, :cond_c

    .line 252
    .line 253
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 254
    .line 255
    .line 256
    move-result-object p0

    .line 257
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    sget-object v0, Lsdz;->b:Lacth;

    .line 262
    .line 263
    invoke-interface {v0}, Lacth;->a()Ljava/lang/Object;

    .line 264
    .line 265
    .line 266
    move-result-object v0

    .line 267
    check-cast v0, Laday;

    .line 268
    .line 269
    const-string v1, "input"

    .line 270
    .line 271
    if-nez p0, :cond_b

    .line 272
    .line 273
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 274
    .line 275
    .line 276
    :cond_b
    iget-object v0, v0, Laday;->a:Ljava/util/regex/Pattern;

    .line 277
    .line 278
    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    invoke-virtual {p0, v3}, Ljava/util/regex/Matcher;->replaceFirst(Ljava/lang/String;)Ljava/lang/String;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    const-string v0, "replaceFirst(...)"

    .line 287
    .line 288
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    invoke-virtual {p1}, Lpfx;->d()I

    .line 292
    .line 293
    .line 294
    move-result v0

    .line 295
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 296
    .line 297
    .line 298
    move-result v1

    .line 299
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 300
    .line 301
    .line 302
    move-result v0

    .line 303
    invoke-virtual {p1}, Lpfx;->c()I

    .line 304
    .line 305
    .line 306
    move-result v1

    .line 307
    invoke-virtual {p1}, Lpfx;->o()Z

    .line 308
    .line 309
    .line 310
    move-result v2

    .line 311
    invoke-static {p0, v0, v1, v2}, Lqev;->S(Ljava/lang/String;IIZ)Lsdz;

    .line 312
    .line 313
    .line 314
    move-result-object v0

    .line 315
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 316
    .line 317
    .line 318
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 319
    .line 320
    .line 321
    move-result-object p0

    .line 322
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 323
    .line 324
    .line 325
    move-object p0, v0

    .line 326
    goto :goto_2

    .line 327
    :cond_c
    invoke-virtual {p0, p1, v0}, Lqev;->R(Lpfx;Landroid/view/inputmethod/EditorInfo;)Lsdz;

    .line 328
    .line 329
    .line 330
    move-result-object p0

    .line 331
    goto :goto_2

    .line 332
    :cond_d
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 333
    .line 334
    .line 335
    move-result-object p0

    .line 336
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 337
    .line 338
    .line 339
    move-result-object p0

    .line 340
    invoke-virtual {p1}, Lpfx;->d()I

    .line 341
    .line 342
    .line 343
    move-result v0

    .line 344
    invoke-virtual {p1}, Lpfx;->c()I

    .line 345
    .line 346
    .line 347
    move-result v1

    .line 348
    invoke-virtual {p1}, Lpfx;->o()Z

    .line 349
    .line 350
    .line 351
    move-result p1

    .line 352
    invoke-static {p0, v0, v1, p1}, Lqev;->S(Ljava/lang/String;IIZ)Lsdz;

    .line 353
    .line 354
    .line 355
    move-result-object p0
    :try_end_1
    .catch Ljava/lang/StringIndexOutOfBoundsException; {:try_start_1 .. :try_end_1} :catch_0

    .line 356
    :goto_2
    return-object p0

    .line 357
    :catch_0
    move-exception p0

    .line 358
    new-instance p1, Ljava/lang/StringIndexOutOfBoundsException;

    .line 359
    .line 360
    invoke-virtual {p0}, Ljava/lang/StringIndexOutOfBoundsException;->getMessage()Ljava/lang/String;

    .line 361
    .line 362
    .line 363
    move-result-object p0

    .line 364
    invoke-static {p2}, Lodi;->m(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 365
    .line 366
    .line 367
    move-result-object p2

    .line 368
    new-instance v0, Ljava/lang/StringBuilder;

    .line 369
    .line 370
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 371
    .line 372
    .line 373
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 374
    .line 375
    .line 376
    const-string p0, ", editorInfo:"

    .line 377
    .line 378
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 379
    .line 380
    .line 381
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 382
    .line 383
    .line 384
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 385
    .line 386
    .line 387
    move-result-object p0

    .line 388
    invoke-direct {p1, p0}, Ljava/lang/StringIndexOutOfBoundsException;-><init>(Ljava/lang/String;)V

    .line 389
    .line 390
    .line 391
    throw p1
.end method
